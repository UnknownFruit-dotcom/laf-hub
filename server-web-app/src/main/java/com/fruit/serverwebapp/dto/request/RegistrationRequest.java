package com.fruit.serverwebapp.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record RegistrationRequest(
        @NotBlank @Size(min = 4, max = 18) String login,
        @NotBlank @Size(min = 10, max = 64) String password) { }