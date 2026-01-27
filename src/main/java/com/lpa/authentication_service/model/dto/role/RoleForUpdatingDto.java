package com.lpa.authentication_service.model.dto.role;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.validation.constraints.NotBlank;
import lombok.Builder;

@Builder
@JsonIgnoreProperties(ignoreUnknown = true)
public record RoleForUpdatingDto(
        @NotBlank(message = "name property is mandatory")
        String name,
        String description
) {}
