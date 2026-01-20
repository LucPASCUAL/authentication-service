package com.lpa.authentication_service.controller;

import com.lpa.authentication_service.exception.role.RoleNotFoundException;
import com.lpa.authentication_service.exception.UsernameAlreadyExistsException;
import com.lpa.authentication_service.model.AuthenticationResponse;
import com.lpa.authentication_service.model.Credentials;
import com.lpa.authentication_service.service.security.AuthenticationService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping(path = "/api/auth", version = "1")
@RequiredArgsConstructor
public class AuthenticationController {

    private final AuthenticationService authService;

    @PostMapping("/register")
    public ResponseEntity<AuthenticationResponse> register(@Valid @RequestBody Credentials request
    ) throws UsernameAlreadyExistsException, RoleNotFoundException {
        return ResponseEntity.ok(authService.register(request));
    }

    @PostMapping("/login")
    public ResponseEntity<AuthenticationResponse> authenticate(@Valid @RequestBody Credentials request
    ) {
        return ResponseEntity.ok(authService.authenticate(request));
    }
}
