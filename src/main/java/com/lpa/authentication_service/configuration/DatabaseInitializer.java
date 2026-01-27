package com.lpa.authentication_service.configuration;

import com.lpa.authentication_service.model.entity.Role;
import com.lpa.authentication_service.model.enums.RoleEnum;
import com.lpa.authentication_service.repository.RoleRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.Optional;

@RequiredArgsConstructor
@Configuration
public class DatabaseInitializer {

        private final RoleRepository roleRepository;

        @Bean
        CommandLineRunner loadInitialData() {
            return args -> loadDefaultRole();
        }

        private void loadDefaultRole() {
            Optional<Role> defaultRole = roleRepository.findByNameIgnoreCase(RoleEnum.ROLE_USER.name());
            defaultRole.ifPresentOrElse(
                    _ -> {}, // do nothing
                    () -> {
                        Role role = Role.builder()
                                .name(RoleEnum.ROLE_USER.name())
                                .description("Default role")
                                .build();
                        roleRepository.save(role);
                    }
            );
        }
}
