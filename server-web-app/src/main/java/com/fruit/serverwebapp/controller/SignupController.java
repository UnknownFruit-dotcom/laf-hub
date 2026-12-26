package com.fruit.serverwebapp.controller;

import com.fruit.serverwebapp.dto.request.RegistrationRequest;
import com.fruit.serverwebapp.dto.response.UserResponse;
import com.fruit.serverwebapp.service.UserService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/signup")
public class SignupController {
    private final UserService userService;

    @PostMapping
    public ResponseEntity<UserResponse> signUp(@Valid @RequestBody RegistrationRequest request) {
        UserResponse userResponse = userService.createUser(request);

        URI location = ServletUriComponentsBuilder.fromPath("/api/users/me")
                .build()
                .toUri();
        return ResponseEntity.created(location).body(userResponse);
    }
}
