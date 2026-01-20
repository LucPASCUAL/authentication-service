package com.lpa.authentication_service.model.dto.privilege;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.validation.constraints.NotBlank;

@JsonIgnoreProperties(ignoreUnknown = true)
public record PrivilegeToCreateDto(
   @NotBlank(message = "name property is mandatory")
   String name,
   String description
) {}
