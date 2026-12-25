package com.fruit.serverwebapp.dto.request;

import jakarta.validation.constraints.NotBlank;

public record UserLoginUpdateRequest(
        @NotBlank String login) {
}
