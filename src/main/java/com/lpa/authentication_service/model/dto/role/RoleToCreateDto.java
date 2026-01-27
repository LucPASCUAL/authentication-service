package com.lpa.authentication_service.model.dto.role;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.validation.constraints.NotBlank;
import lombok.Builder;

import java.util.Set;

@Builder
@JsonIgnoreProperties(ignoreUnknown = true)
public record RoleToCreateDto(

        @NotBlank(message = "name property is mandatory")
        String name,
        String description,
        Set<String> privileges
) {}
