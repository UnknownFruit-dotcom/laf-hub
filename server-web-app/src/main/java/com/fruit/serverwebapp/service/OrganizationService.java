package com.fruit.serverwebapp.service;

import com.fruit.serverwebapp.config.PasscodeGenerator;
import com.fruit.serverwebapp.dto.request.OrganizationRequest;
import com.fruit.serverwebapp.dto.request.OrganizationUpdateRequest;
import com.fruit.serverwebapp.dto.response.OrganizationCreatedResponse;
import com.fruit.serverwebapp.dto.response.OrganizationResponse;
import com.fruit.serverwebapp.dto.response.ParticipationResponse;
import com.fruit.serverwebapp.exception.AlreadyJoinedException;
import com.fruit.serverwebapp.exception.NotJoinedException;
import com.fruit.serverwebapp.exception.OrganizationDeactivatedException;
import com.fruit.serverwebapp.exception.ResourceNotFoundException;
import com.fruit.serverwebapp.mapper.OrganizationMapper;
import com.fruit.serverwebapp.model.Organization;
import com.fruit.serverwebapp.model.User;
import com.fruit.serverwebapp.model.UserOrganization;
import com.fruit.serverwebapp.repository.OrganizationRepository;
import com.fruit.serverwebapp.repository.UserOrganizationRepository;
import com.fruit.serverwebapp.repository.UserRepository;
import com.fruit.serverwebapp.security.PasscodeHasher;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class OrganizationService {

    private final UserRepository userRepository;
    private final OrganizationRepository organizationRepository;
    private final UserOrganizationRepository userOrganizationRepository;
    private final OrganizationMapper organizationMapper;
    private final PasscodeHasher passcodeHasher;
    private final PasscodeGenerator passcodeGenerator;

    public List<OrganizationResponse> getOrgs(Boolean isActive) {
        return organizationMapper.toResponseList(organizationRepository.findFiltered(isActive, true));
    }

    public OrganizationResponse getOrgById(Long id) {
        Organization organization = organizationRepository.findByIdAndIsPublicIsTrue(id)
                .orElseThrow(() -> new ResourceNotFoundException("Organization not found with id: " + id));
        return organizationMapper.toResponse(organization);
    }

    public List<OrganizationResponse> getOrgsForAdmin(Boolean isActive, Boolean isPublic) {
        return organizationMapper.toResponseList(organizationRepository.findFiltered(isActive, isPublic));
    }

    public OrganizationResponse getOrgByIdForAdmin(Long id) {
        Organization organization = organizationRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Organization not found with id: " + id));
        return organizationMapper.toResponse(organization);
    }

    @Transactional
    public OrganizationCreatedResponse createOrg(OrganizationRequest request, Long userId) {
        Organization organization = organizationMapper.toEntity(request);

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with id:" + userId));
        organization.setCreatedBy(user);

        String passcode = generateUniquePasscode();
        organization.setVerificationCodeHash(passcodeHasher.hash(passcode));

        organization.setCreatedAt(LocalDateTime.now());
        organization.setLastActivityAt(LocalDateTime.now());

        Organization saved = organizationRepository.save(organization);
        return organizationMapper.toCreatedResponse(saved, passcode);
    }

    private String generateUniquePasscode() {
        for (int i = 0; i < 5; i++) {
            String passcode = passcodeGenerator.generatePasscode();
            if (!organizationRepository.existsByVerificationCodeHash(passcodeHasher.hash(passcode))) {
                return passcode;
            }
        }
        throw new IllegalStateException("Could not generate a unique passcode");
    }

    @Transactional
    public ParticipationResponse joinOrg(Long orgId, Long userId, String passcode) {
        Organization org = organizationRepository.findByIdAndIsPublicIsTrue(orgId)
                .orElseThrow(() -> new ResourceNotFoundException("Organization not found with id: " + orgId));
        return confirmJoining(org, userId, passcode, true);
    }

    @Transactional
    public ParticipationResponse joinPrivateOrg(Long userId, String passcode) {
        String hash = passcodeHasher.hash(passcode);
        Organization org = organizationRepository.findByVerificationCodeHash(hash)
                .orElseThrow(() -> new BadCredentialsException("Invalid passcode"));
        return confirmJoining(org, userId, passcode, false);
    }

    private ParticipationResponse confirmJoining(Organization org,
                                                 Long userId,
                                                 String passcode,
                                                 boolean verifyPasscode) {
        if (verifyPasscode && !passcodeHasher.hash(passcode).equals(org.getVerificationCodeHash())) {
            throw new BadCredentialsException("Invalid passcode");
        }

        if (Boolean.FALSE.equals(org.getIsActive())) {
            throw new OrganizationDeactivatedException(
                    "Organization with id " + org.getId() + " has been deactivated");
        }

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with id:" + userId));

        if (userOrganizationRepository.existsByUserAndOrganization(user, org)) {
            throw new AlreadyJoinedException(
                    "User with id " + user.getId() + " has already joined the organization \"" + org.getTitle() + "\"");
        }

        var participation = new UserOrganization();
        participation.setOrganization(org);
        participation.setUser(user);
        participation.setJoinedAt(LocalDateTime.now());

        org.setLastActivityAt(LocalDateTime.now());
        organizationRepository.save(org);

        return organizationMapper.toParticipationResponse(userOrganizationRepository.save(participation));
    }

    @Transactional
    public void leaveOrg(Long orgId, Long userId) {
        Organization organization = organizationRepository.findById(orgId)
                .orElseThrow(() -> new ResourceNotFoundException("Organization not found with id: " + orgId));

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with id:" + userId));

        UserOrganization participation = userOrganizationRepository.findByUserAndOrganization(user, organization)
            .orElseThrow(() -> new NotJoinedException("User with id " + userId + " has not joined the organization \"" + organization.getTitle() + "\""));

        organization.setLastActivityAt(LocalDateTime.now());
        organizationRepository.save(organization);

        userOrganizationRepository.deleteById(participation.getId());
    }

    @Transactional
    public OrganizationResponse updateOrg(Long id, OrganizationUpdateRequest request) {
        Organization organization = organizationRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Organization not found with id: " + id));

        organizationMapper.updateOrganizationFromDto(request, organization);

        return organizationMapper.toResponse(organizationRepository.save(organization));
    }

    @Transactional
    public int deleteExpiredDeactivatedOrganizations() {
        var threshold = LocalDateTime.now().minusMonths(4);
        List<Organization> expired = organizationRepository.findExpiredDeactivated(threshold);
        organizationRepository.deleteAll(expired);
        return expired.size();
    }

    @Transactional
    public void deleteOrg(Long id) {
        if (!organizationRepository.existsById(id)) {
            throw new ResourceNotFoundException("Organization not found with id: " + id);
        }
        organizationRepository.deleteById(id);
    }
}
