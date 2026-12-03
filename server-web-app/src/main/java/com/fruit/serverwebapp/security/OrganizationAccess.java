package com.fruit.serverwebapp.security;

import com.fruit.serverwebapp.repository.OrganizationRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component("orgAccess")
@RequiredArgsConstructor
public class OrganizationAccess {
    private final OrganizationRepository organizationRepository;

    public boolean isOwner(Long orgId, Long userId) {
        return organizationRepository.existsByIdAndCreatedById(orgId, userId);
    }
}