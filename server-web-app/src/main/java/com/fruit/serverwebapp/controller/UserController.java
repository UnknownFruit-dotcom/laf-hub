package com.fruit.serverwebapp.controller;

import com.fruit.serverwebapp.dto.request.UserLoginUpdateRequest;
import com.fruit.serverwebapp.dto.response.UserResponse;
import com.fruit.serverwebapp.security.CustomUserDetails;
import com.fruit.serverwebapp.service.UserService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/users")
public class UserController {
    private final UserService userService;

    @GetMapping("/me")
    public ResponseEntity<UserResponse> getMe(@AuthenticationPrincipal CustomUserDetails currentUser) {
        return ResponseEntity.ok(userService.getMe(currentUser.getId()));
    }

    @PatchMapping("/me")
    public ResponseEntity<UserResponse> updateLogin(
            @AuthenticationPrincipal CustomUserDetails currentUser,
            @Valid @RequestBody UserLoginUpdateRequest request) {
        return ResponseEntity.ok(userService.updateLogin(currentUser.getId(), request));
    }
}
