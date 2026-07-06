package com.technova.shop.service;

import com.technova.shop.dto.AssignRolesRequest;
import com.technova.shop.dto.UserResponse;
import com.technova.shop.entity.Role;
import com.technova.shop.exception.BusinessException;
import com.technova.shop.exception.ResourceNotFoundException;
import com.technova.shop.repository.RoleRepository;
import com.technova.shop.repository.UserRepository;
import java.util.Set;
import java.util.stream.Collectors;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class UserAdminService {
    private final UserRepository userRepository;
    private final RoleRepository roleRepository;

    public UserAdminService(UserRepository userRepository, RoleRepository roleRepository) {
        this.userRepository = userRepository;
        this.roleRepository = roleRepository;
    }

    @Transactional
    public UserResponse assignRoles(Long userId, AssignRolesRequest request) {
        var user = userRepository.findWithRolesById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
        Set<Role> roles = request.roles().stream()
                .map(roleName -> roleRepository.findByName(roleName)
                        .orElseThrow(() -> new BusinessException("Role not found: " + roleName)))
                .collect(Collectors.toSet());
        user.setRoles(roles);
        return toResponse(user);
    }

    private UserResponse toResponse(com.technova.shop.entity.User user) {
        Set<String> roles = user.getRoles().stream()
                .map(role -> role.getName().name())
                .collect(Collectors.toSet());
        return new UserResponse(user.getId(), user.getFullName(), user.getEmail(), user.isEnabled(), roles);
    }
}
