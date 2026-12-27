package com.fruit.serverwebapp.controller;

import com.fruit.serverwebapp.dto.request.ChangeUserRoleRequest;
import com.fruit.serverwebapp.dto.request.UserCreationRequest;
import com.fruit.serverwebapp.dto.request.UserUpdateRequest;
import com.fruit.serverwebapp.dto.response.ItemResponse;
import com.fruit.serverwebapp.dto.response.OrganizationResponse;
import com.fruit.serverwebapp.dto.response.UserResponse;
import com.fruit.serverwebapp.model.ItemStatus;
import com.fruit.serverwebapp.security.CustomUserDetails;
import com.fruit.serverwebapp.service.ItemService;
import com.fruit.serverwebapp.service.OrganizationService;
import com.fruit.serverwebapp.service.UserService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;
import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/admin")
@PreAuthorize("hasRole('ADMIN')")
public class AdminController {
    private final OrganizationService organizationService;
    private final ItemService itemService;
    private final UserService userService;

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

    @GetMapping("/users")
    public ResponseEntity<List<UserResponse>> getUsers(@RequestParam(required = false) Boolean isActive) {
        return ResponseEntity.ok(userService.getUsers(isActive));
    }

    @GetMapping("/users/{id}")
    public ResponseEntity<UserResponse> getUser(@PathVariable Long id) {
        return ResponseEntity.ok(userService.getUserById(id));
    }

    @PatchMapping("/users/{id}")
    public ResponseEntity<UserResponse> updateUser(
            @PathVariable Long id,
            @Valid @RequestBody UserUpdateRequest request,
            @AuthenticationPrincipal CustomUserDetails currentUser) {
        return ResponseEntity.ok(userService.updateUser(id, request, currentUser.getId()));
    }

    @PostMapping("/users")
    public ResponseEntity<UserResponse> createUser(@Valid @RequestBody UserCreationRequest request) {
        UserResponse userResponse = userService.createUser(request);

        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(userResponse.id())
                .toUri();
        return ResponseEntity.created(location).body(userResponse);
    }

    @PatchMapping("/users/{id}/role")
    public ResponseEntity<UserResponse> changeUserRole(
            @PathVariable Long id,
            @Valid @RequestBody ChangeUserRoleRequest request,
            @AuthenticationPrincipal CustomUserDetails currentUser) {
        return ResponseEntity.ok(userService.changeUserRole(id, request, currentUser.getId()));
    }
}