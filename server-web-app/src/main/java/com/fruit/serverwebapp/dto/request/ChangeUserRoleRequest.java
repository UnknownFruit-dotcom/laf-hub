package com.fruit.serverwebapp.dto.request;

import com.fruit.serverwebapp.model.Role;
import jakarta.validation.constraints.NotNull;

public record ChangeUserRoleRequest(
        @NotNull Role role) {
}
