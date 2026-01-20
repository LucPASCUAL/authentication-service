package com.lpa.authentication_service.model.dto.privilege;

import com.fasterxml.jackson.annotation.JsonInclude;

@JsonInclude(JsonInclude.Include.NON_NULL) //parameter won't be displayed if it's null
public record PrivilegeDto(
        Long id,
        String name,
        String description
) {}
