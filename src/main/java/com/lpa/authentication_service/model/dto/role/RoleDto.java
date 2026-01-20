package com.lpa.authentication_service.model.dto.role;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.lpa.authentication_service.model.dto.privilege.PrivilegeDto;

import java.util.List;

@JsonInclude(JsonInclude.Include.NON_EMPTY) //parameter won't be displayed if it's null or empty
public record RoleDto(
        Long id,
        String name,
        String description,
        List<PrivilegeDto> privileges
) {}
