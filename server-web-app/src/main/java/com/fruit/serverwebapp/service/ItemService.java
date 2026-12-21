package com.fruit.serverwebapp.service;

import com.fruit.serverwebapp.dto.request.ChangeItemStatusRequest;
import com.fruit.serverwebapp.dto.request.ItemRequest;
import com.fruit.serverwebapp.dto.response.ItemResponse;
import com.fruit.serverwebapp.exception.ResourceNotFoundException;
import com.fruit.serverwebapp.exception.SameStatusException;
import com.fruit.serverwebapp.mapper.ItemMapper;
import com.fruit.serverwebapp.model.*;
import com.fruit.serverwebapp.repository.ItemRepository;
import com.fruit.serverwebapp.repository.OrganizationRepository;
import com.fruit.serverwebapp.repository.UserOrganizationRepository;
import com.fruit.serverwebapp.repository.UserRepository;
import com.fruit.serverwebapp.security.CustomUserDetails;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Objects;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class ItemService {

    private final ItemRepository itemRepository;
    private final UserRepository userRepository;
    private final OrganizationRepository organizationRepository;
    private final UserOrganizationRepository userOrganizationRepository;
    private final ItemMapper itemMapper;

    public ItemResponse getItemById(Long id, CustomUserDetails currentUser) {
        Item item = itemRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Item not found with id: " + id));

        boolean isAdmin = Role.ADMIN.equals(currentUser.getRole());
        boolean isPublicOrg = Boolean.TRUE.equals(item.getOrganization().getIsPublic());

        if (!isAdmin && !isPublicOrg
                && !userOrganizationRepository.existsByUserIdAndOrganization(currentUser.getId(), item.getOrganization())) {
            throw new ResourceNotFoundException("Item not found with id: " + id);
        }
        return itemMapper.toResponse(item);
    }

    public List<ItemResponse> getItems(ItemStatus status, Long organizationId, Long foundById, CustomUserDetails currentUser) {
        List<Item> items = Role.ADMIN.equals(currentUser.getRole())
                ? itemRepository.findFilteredForAdmin(status, organizationId, foundById)
                : itemRepository.findFiltered(status, organizationId, foundById, currentUser.getId());

        return itemMapper.toResponseList(items);
    }

    public ItemResponse getItemByIdForAdmin(Long id) {
        Item item = itemRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Item not found with id: " + id));

        return itemMapper.toResponse(item);
    }

    public List<ItemResponse> getItemsForAdmin(ItemStatus status, Long organizationId, Long foundById) {
        return itemMapper.toResponseList(
                itemRepository.findFilteredForAdmin(status, organizationId, foundById)
        );
    }

    @Transactional
    public ItemResponse createItem(ItemRequest request, CustomUserDetails currentUser) {
        Item item = itemMapper.toEntity(request);

        User user = userRepository.findById(currentUser.getId())
                .orElseThrow(() -> new ResourceNotFoundException("User not found with id:" + currentUser.getId()));
        item.setFoundBy(user);

        Organization organization = organizationRepository.findById(request.organizationId())
                        .orElseThrow(() -> new ResourceNotFoundException("Organization not found with id:" + request.organizationId()));

        if (!userOrganizationRepository.existsByUserIdAndOrganization(user.getId(), organization)
                && !currentUser.getRole().equals(Role.ADMIN)) {
            throw new AccessDeniedException("You can not assign items to this organization");
        }

        item.setOrganization(organization);

        item.setCreatedAt(LocalDateTime.now());
        Item saved = itemRepository.save(item);
        return itemMapper.toResponse(saved);
    }

    @Transactional
    public ItemResponse changeItemStatus(Long itemId, ChangeItemStatusRequest request, CustomUserDetails currentUser) {
        Item item = itemRepository.findById(itemId)
                .orElseThrow(() -> new ResourceNotFoundException("Item not found with id: " + itemId));

        if (!Role.ADMIN.equals(currentUser.getRole()) && !Objects.equals(item.getFoundBy().getId(), currentUser.getId())) {
            if (Boolean.FALSE.equals(item.getOrganization().getIsPublic())) {
                throw new ResourceNotFoundException("Item not found with id: " + itemId);
            }

            throw new AccessDeniedException("You can not edit this item");
        }

        if (item.getStatus().equals(request.newStatus())) {
            throw new SameStatusException("Item with id " + itemId + " already has this status (" + request.newStatus() + ")");
        }

        item.setStatus(request.newStatus());
        return itemMapper.toResponse(itemRepository.save(item));
    }

    @Transactional
    public void deleteItem(Long id, CustomUserDetails currentUser) {
        Item item = itemRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Item not found with id: " + id));

        if (!Role.ADMIN.equals(currentUser.getRole()) && !Objects.equals(item.getFoundBy().getId(), currentUser.getId()))
        {
            if (Boolean.FALSE.equals(item.getOrganization().getIsPublic())) {
                throw new ResourceNotFoundException("Item not found with id: " + id);
            }

            throw new AccessDeniedException("You can not delete this item");
        }
        itemRepository.deleteById(id);
    }
}
