package com.fruit.serverwebapp.controller;

import com.fruit.serverwebapp.dto.request.ChangeItemStatusRequest;
import com.fruit.serverwebapp.dto.request.ItemRequest;
import com.fruit.serverwebapp.dto.response.ItemResponse;
import com.fruit.serverwebapp.model.ItemStatus;
import com.fruit.serverwebapp.security.CustomUserDetails;
import com.fruit.serverwebapp.service.ItemService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/items")
public class ItemController {
    private final ItemService itemService;

    @GetMapping("/{id}")
    public ResponseEntity<ItemResponse> getItem(
            @PathVariable Long id,
            @AuthenticationPrincipal CustomUserDetails currentUser) {
        return ResponseEntity.ok(itemService.getItemById(id, currentUser));
    }

    @GetMapping()
    public ResponseEntity<List<ItemResponse>> getItems(
            @RequestParam(required = false) ItemStatus status,
            @RequestParam(required = false) Long organizationId,
            @RequestParam(name = "foundBy", required = false) Long foundById,
            @AuthenticationPrincipal CustomUserDetails currentUser) {
        return ResponseEntity.ok(itemService.getItems(status, organizationId, foundById, currentUser));
    }

    @PostMapping
    public ResponseEntity<ItemResponse> createItem(
            @Valid @RequestBody ItemRequest request,
            @AuthenticationPrincipal CustomUserDetails currentUser) {
        return ResponseEntity.ok(itemService.createItem(request, currentUser));
    }

    @PatchMapping("/{id}/status")
    public ResponseEntity<ItemResponse> changeItemStatus(
            @PathVariable Long id,
            @Valid @RequestBody ChangeItemStatusRequest request,
            @AuthenticationPrincipal CustomUserDetails currentUser) {
        return ResponseEntity.ok(itemService.changeItemStatus(id, request, currentUser));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteItem(
            @PathVariable Long id,
            @AuthenticationPrincipal CustomUserDetails currentUser) {
        itemService.deleteItem(id, currentUser);
        return ResponseEntity.noContent().build();
    }
}
