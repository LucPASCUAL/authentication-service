package com.lpa.authentication_service.model;

import lombok.Builder;

@Builder
public record AuthenticationResponse(
        String token
) {}
