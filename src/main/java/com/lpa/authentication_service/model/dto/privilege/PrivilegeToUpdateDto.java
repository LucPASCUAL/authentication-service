package com.lpa.authentication_service.model.dto.privilege;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

@JsonIgnoreProperties(ignoreUnknown = true)
public record PrivilegeToUpdateDto(
        String name,
        String description
) {}
