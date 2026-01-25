package com.lpa.authentication_service.model.dto;

import lombok.Builder;

@Builder
public record UserDto(
        Long id,
        String username
) {}
