package com.lpa.authentication_service.model.dto.role;

import jakarta.validation.constraints.NotEmpty;

import java.util.Set;

/**
  * DTO used to associated list of {@link com.lpa.authentication_service.model.entity.Privilege} to an existing {@link com.lpa.authentication_service.model.entity.Role}
  *
  * @param privileges the list of privilege names to associated
  */
public record PrivilegesToAssociate(
        @NotEmpty(message = "the list of privileges cannot be empty")
        Set<String> privileges
) {}
