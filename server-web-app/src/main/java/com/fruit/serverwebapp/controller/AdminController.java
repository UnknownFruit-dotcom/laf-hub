package com.fruit.serverwebapp.controller;

import com.fruit.serverwebapp.dto.response.ItemResponse;
import com.fruit.serverwebapp.dto.response.OrganizationResponse;
import com.fruit.serverwebapp.model.ItemStatus;
import com.fruit.serverwebapp.service.ItemService;
import com.fruit.serverwebapp.service.OrganizationService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/admin")
@PreAuthorize("hasRole('ADMIN')")
public class AdminController {
    private final OrganizationService organizationService;
    private final ItemService itemService;

    @GetMapping("/organizations")
    public ResponseEntity<List<OrganizationResponse>> getOrgs(
            @RequestParam(required = false) Boolean isActive,
            @RequestParam(required = false) Boolean isPublic) {
        return ResponseEntity.ok(organizationService.getOrgsForAdmin(isActive, isPublic));
    }

    @GetMapping("/organizations/{id}")
    public ResponseEntity<OrganizationResponse> getOrg(@PathVariable Long id) {
        return ResponseEntity.ok(organizationService.getOrgByIdForAdmin(id));
    }

    @GetMapping("/items")
    public ResponseEntity<List<ItemResponse>> getItems(
            @RequestParam(required = false) ItemStatus status,
            @RequestParam(required = false) Long organizationId,
            @RequestParam(name = "foundBy", required = false) Long foundById) {
        return ResponseEntity.ok(itemService.getItemsForAdmin(status, organizationId, foundById));
    }

    @GetMapping("/items/{id}")
    public ResponseEntity<ItemResponse> getItem(@PathVariable Long id) {
        return ResponseEntity.ok(itemService.getItemByIdForAdmin(id));
    }
}