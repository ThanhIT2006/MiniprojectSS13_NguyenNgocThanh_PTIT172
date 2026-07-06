package com.technova.shop.config;

import com.technova.shop.entity.Role;
import com.technova.shop.entity.RoleName;
import com.technova.shop.entity.User;
import com.technova.shop.repository.RoleRepository;
import com.technova.shop.repository.UserRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

@Configuration
public class DataInitializer {
    @Bean
    CommandLineRunner seedRolesAndAdmin(
            RoleRepository roleRepository,
            UserRepository userRepository,
            PasswordEncoder passwordEncoder
    ) {
        return args -> {
            for (RoleName roleName : RoleName.values()) {
                roleRepository.findByName(roleName).orElseGet(() -> {
                    Role role = new Role();
                    role.setName(roleName);
                    return roleRepository.save(role);
                });
            }

            if (!userRepository.existsByEmail("manager@technova.com")) {
                Role managerRole = roleRepository.findByName(RoleName.MANAGER).orElseThrow();
                User manager = new User();
                manager.setFullName("TechNova Manager");
                manager.setEmail("manager@technova.com");
                manager.setPassword(passwordEncoder.encode("Manager@123"));
                manager.getRoles().add(managerRole);
                userRepository.save(manager);
            }
        };
    }
}
