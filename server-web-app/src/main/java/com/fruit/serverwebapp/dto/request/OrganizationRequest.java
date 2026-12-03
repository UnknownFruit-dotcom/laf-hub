package com.fruit.serverwebapp.dto.request;

import jakarta.validation.constraints.NotBlank;

/**
 * DTO for {@link com.fruit.serverwebapp.model.Organization}
 */
public record OrganizationRequest(
        @NotBlank String title,
        String description,
        Boolean isPublic,
        String contactInformation) {
}