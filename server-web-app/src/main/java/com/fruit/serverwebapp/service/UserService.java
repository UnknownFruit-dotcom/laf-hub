package com.fruit.serverwebapp.service;

import com.fruit.serverwebapp.dto.request.*;
import com.fruit.serverwebapp.dto.response.UserResponse;
import com.fruit.serverwebapp.exception.AlreadyExistsException;
import com.fruit.serverwebapp.exception.LastAdminException;
import com.fruit.serverwebapp.exception.ResourceNotFoundException;
import com.fruit.serverwebapp.exception.SameRoleException;
import com.fruit.serverwebapp.mapper.UserMapper;
import com.fruit.serverwebapp.model.Role;
import com.fruit.serverwebapp.model.User;
import com.fruit.serverwebapp.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class UserService {
    private final UserRepository userRepository;
    private final UserMapper userMapper;
    private final PasswordEncoder passwordEncoder;

    @Transactional
    public UserResponse getMe(Long id) {
        User user = userRepository.findByIdAndIsActiveIsTrue(id)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with id:" + id));

        return userMapper.toResponse(user);
    }

    @Transactional
    public UserResponse createUser(UserCreationRequest request) {
        return createUserInternal(request.login(), request.password(), Role.USER);
    }

    @Transactional
    public UserResponse createUser(RegistrationRequest request) {
        return createUserInternal(request.login(), request.password(), Role.USER);
    }

    @Transactional
    public UserResponse createAdmin(UserCreationRequest request) {
        return createUserInternal(request.login(), request.password(), Role.ADMIN);
    }

    private UserResponse createUserInternal(String login, String password, Role role) {
        String normalizedLogin = login.trim().toLowerCase();

        if (userRepository.existsByLogin(normalizedLogin)) {
            throw new AlreadyExistsException("User with login '" + normalizedLogin + "' already exists");
        }

        User user = new User();
        user.setLogin(normalizedLogin);
        user.setRole(role);
        user.setCreatedAt(LocalDateTime.now());
        user.setIsActive(Boolean.TRUE);

        String hashedPassword = passwordEncoder.encode(password);
        user.setPasswordHash(hashedPassword);

        User saved = userRepository.save(user);
        return userMapper.toResponse(saved);
    }

    public List<UserResponse> getUsers(Boolean isActive) {
        return userMapper.toResponseList(userRepository.findFiltered(isActive));
    }

    public UserResponse getUserById(Long id) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with id:" + id));
        return userMapper.toResponse(user);
    }

    @Transactional
    public UserResponse updateUser(Long targetId, UserUpdateRequest request, Long actorId) {
        if (actorId == null || actorId.equals(targetId)) {
            throw new AccessDeniedException("Cannot change your own activity status");
        }

        User user = userRepository.findById(targetId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with id: " + targetId));

        if (request.login() != null && !request.login().isBlank()) {
            String normalizedLogin = request.login().trim().toLowerCase();
            if (userRepository.existsByLoginAndIdNot(normalizedLogin, targetId)) {
                throw new AlreadyExistsException("User with login \"" + normalizedLogin + "\" already exists");
            }
            user.setLogin(normalizedLogin);
        }

        if (request.isActive() != null) {
            if (Boolean.TRUE.equals(user.getIsActive()) && !request.isActive()) {
                assertNotLastActiveAdmin(user, "Cannot deactivate the last active admin");
            }
            user.setIsActive(request.isActive());
        }

        return userMapper.toResponse(userRepository.save(user));
    }

    @Transactional
    public UserResponse updateLogin(Long id, UserLoginUpdateRequest request) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with id:" + id));

        String newLogin = request.login().trim().toLowerCase();

        if (userRepository.existsByLoginAndIdNot(newLogin, id)) {
            throw new AlreadyExistsException(
                    "User with login \"" + newLogin + "\" already exists");
        }

        user.setLogin(newLogin);

        return userMapper.toResponse(user);
    }

    @Transactional
    public UserResponse changeUserRole(Long targetId, ChangeUserRoleRequest request, Long actorId) {
        if (actorId == null || actorId.equals(targetId)) {
            throw new AccessDeniedException("Cannot change your own role");
        }

        User user = userRepository.findById(targetId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with id: " + targetId));

        Role newRole = request.role();
        if (user.getRole() == newRole) {
            throw new SameRoleException("User \"" + user.getLogin() + "\" already has role \"" + newRole + "\"");
        }

        if (user.getRole() == Role.ADMIN && newRole != Role.ADMIN) {
            assertNotLastActiveAdmin(user, "Cannot demote the last active admin");
        }

        user.setRole(newRole);
        return userMapper.toResponse(userRepository.save(user));
    }

    private void assertNotLastActiveAdmin(User user, String message) {
        if (user.getRole() == Role.ADMIN && Boolean.TRUE.equals(user.getIsActive())) {
            long activeAdmins = userRepository.countByRoleAndIsActiveTrue(Role.ADMIN);
            if (activeAdmins <= 1) {
                throw new LastAdminException(message);
            }
        }
    }
}
