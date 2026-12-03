package com.fruit.serverwebapp.controller;

import com.fruit.serverwebapp.dto.request.JoinRequest;
import com.fruit.serverwebapp.dto.request.OrganizationRequest;
import com.fruit.serverwebapp.dto.request.OrganizationUpdateRequest;

import com.fruit.serverwebapp.dto.response.OrganizationCreatedResponse;
import com.fruit.serverwebapp.dto.response.OrganizationResponse;
import com.fruit.serverwebapp.dto.response.ParticipationResponse;
import com.fruit.serverwebapp.security.CustomUserDetails;
import com.fruit.serverwebapp.service.OrganizationService;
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
@RequestMapping("/api/organizations")
public class OrganizationController {
    private final OrganizationService organizationService;

    @GetMapping()
    public ResponseEntity<List<OrganizationResponse>> getOrgs(@RequestParam(required = false) Boolean isActive) {
        return ResponseEntity.ok(organizationService.getOrgs(isActive));
    }

    @GetMapping("/{id}")
    public ResponseEntity<OrganizationResponse> getOrg(@PathVariable Long id) {
        return ResponseEntity.ok(organizationService.getOrgById(id));
    }

    @PostMapping()
    public ResponseEntity<OrganizationCreatedResponse> createOrg(
            @Valid @RequestBody OrganizationRequest request,
            @AuthenticationPrincipal CustomUserDetails currentUser) {
        var orgResponse = organizationService.createOrg(request, currentUser.getId());

        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(orgResponse.id())
                .toUri();
        return ResponseEntity.created(location).body(orgResponse);
    }

    @PostMapping("/{orgId}/join")
    public ResponseEntity<ParticipationResponse> joinOrg(
            @PathVariable Long orgId,
            @AuthenticationPrincipal CustomUserDetails currentUser,
            @Valid @RequestBody JoinRequest request) {
        return ResponseEntity.ok(organizationService.joinOrg(orgId, currentUser.getId(), request.passcode()));
    }

    @PostMapping("/private/join")
    public ResponseEntity<ParticipationResponse> joinPrivateOrg(
            @AuthenticationPrincipal CustomUserDetails currentUser,
            @Valid @RequestBody JoinRequest request) {
        return ResponseEntity.ok(organizationService.joinPrivateOrg(currentUser.getId(), request.passcode()));
    }

    @PostMapping("/{orgId}/leave")
    public ResponseEntity<Void> leaveOrg(
            @PathVariable Long orgId,
            @AuthenticationPrincipal CustomUserDetails currentUser) {
        organizationService.leaveOrg(orgId, currentUser.getId());
        return ResponseEntity.noContent().build();
    }

    @PreAuthorize("hasRole('ADMIN') or @orgAccess.isOwner(#id, principal.id)")
    @PatchMapping("/{id}")
    public ResponseEntity<OrganizationResponse> updateOrg(
            @PathVariable Long id,
            @Valid @RequestBody OrganizationUpdateRequest request) {
        return ResponseEntity.ok(organizationService.updateOrg(id, request));
    }

    @PreAuthorize("hasRole('ADMIN')")
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteOrg(@PathVariable Long id) {
        organizationService.deleteOrg(id);
        return ResponseEntity.noContent().build();
    }
}
