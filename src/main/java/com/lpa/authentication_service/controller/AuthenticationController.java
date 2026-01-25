package com.lpa.authentication_service.controller;

import com.lpa.authentication_service.exception.role.RoleNotFoundException;
import com.lpa.authentication_service.exception.UsernameAlreadyExistsException;
import com.lpa.authentication_service.model.AuthenticationResponse;
import com.lpa.authentication_service.model.Credentials;
import com.lpa.authentication_service.model.dto.UserDto;
import com.lpa.authentication_service.service.security.AuthenticationService;
import com.lpa.authentication_service.utils.ControllerUtils;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URI;

@RestController
@RequestMapping(path = "/api/auth", version = "1")
@RequiredArgsConstructor
public class AuthenticationController {

    private final AuthenticationService authService;

    @PostMapping("/register")
    public ResponseEntity<UserDto> register(@Valid @RequestBody Credentials credentials
    ) throws UsernameAlreadyExistsException, RoleNotFoundException {
        UserDto userDto = authService.register(credentials);
        URI location = ControllerUtils.getUriForCreatedResource(userDto.id());
        return ResponseEntity.created(location).body(userDto);
    }

    @PostMapping("/login")
    public ResponseEntity<AuthenticationResponse> authenticate(@Valid @RequestBody Credentials credentials
    ) {
        return ResponseEntity.ok(authService.authenticate(credentials));
    }
}
