package com.lpa.authentication_service.model.dto.role;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.Builder;

@Builder
@JsonIgnoreProperties(ignoreUnknown = true)
public record RoleToUpdateDto(
        String name,
        String description
) {}
