package com.lpa.authentication_service.model.dto.privilege;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.validation.constraints.NotBlank;

@JsonIgnoreProperties(ignoreUnknown = true)
public record PrivilegeForUpdatingDto(
        @NotBlank(message = "the name is mandatory")
        String name,
        String description
) {}
