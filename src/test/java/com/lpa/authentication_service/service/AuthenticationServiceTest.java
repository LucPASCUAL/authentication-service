package com.lpa.authentication_service.service;

import com.lpa.authentication_service.exception.UsernameAlreadyExistsException;
import com.lpa.authentication_service.exception.role.RoleNotFoundException;
import com.lpa.authentication_service.model.AuthenticationResponse;
import com.lpa.authentication_service.model.Credentials;
import com.lpa.authentication_service.model.entity.Role;
import com.lpa.authentication_service.model.entity.User;
import com.lpa.authentication_service.model.enums.RoleEnum;
import com.lpa.authentication_service.repository.RoleRepository;
import com.lpa.authentication_service.repository.UserRepository;
import com.lpa.authentication_service.service.security.AuthenticationService;
import com.lpa.authentication_service.service.security.CustomUserDetailsService;
import com.lpa.authentication_service.service.security.JwtService;
import lombok.extern.slf4j.Slf4j;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

/**
  * Unit tests for {@link AuthenticationService}
  */
@Slf4j
@ExtendWith(MockitoExtension.class)
class AuthenticationServiceTest {

    @Mock
    private CustomUserDetailsService customUserDetailsService;

    @Mock
    private JwtService jwtService;

    @Mock
    private PasswordEncoder passwordEncoder;

    @Mock
    private UserRepository userRepository;

    @Mock
    private RoleRepository roleRepository;

    @Mock
    private AuthenticationManager authenticationManager;

    @InjectMocks
    private AuthenticationService authenticationService;

    /**
      * Check the {@link AuthenticationService#register(Credentials)} method when credentials are validated
      *
      * @throws UsernameAlreadyExistsException when user already exists in the database (new thrown here)
      * @throws RoleNotFoundException when role not found in database (never thrown here)
      */
    @Test
    void register_whenValidCredentials_thenReturnJwtToken() throws UsernameAlreadyExistsException, RoleNotFoundException {
        Credentials credentials = Credentials.builder()
                .username("test")
                .password("test123")
                .build();
        Role userRole = Role.builder()
                .name(RoleEnum.ROLE_USER.name())
                .build();
        when(roleRepository.findByNameIgnoreCase(RoleEnum.ROLE_USER.name()))
                .thenReturn(Optional.of(userRole));
        when(passwordEncoder.encode("test123")).thenReturn("test123-hashed");
        when(jwtService.generateToken(any(User.class))).thenReturn("jwt-token");
        AuthenticationResponse authResponse = authenticationService.register(credentials);
        assertNotNull(authResponse);
        assertEquals("jwt-token", authResponse.token());
        log.info("The user has been successfully registered, and the JWT token has been sent to him.");
    }

    /**
      * Check the {@link AuthenticationService#register(Credentials)} method where user already exists in the database
      *
      * @throws UsernameAlreadyExistsException when user already exists in the database
      * @throws RoleNotFoundException when role not found in database (never thrown here)
      */
    @Test
    void register_whenUserAlreadyExists_mustThrowUsernameAlreadyExistsException() throws UsernameAlreadyExistsException, RoleNotFoundException {
        Credentials credentials = Credentials.builder()
                .username("test")
                .password("test123")
                .build();
        Role userRole = Role.builder()
                .name(RoleEnum.ROLE_USER.name())
                .build();
        when(roleRepository.findByNameIgnoreCase(RoleEnum.ROLE_USER.name()))
                .thenReturn(Optional.of(userRole));
        when(passwordEncoder.encode("test123")).thenReturn("test123-hashed");
        doThrow(new DataIntegrityViolationException("duplicate key"))
                .when(userRepository)
                .save(any(User.class));
        assertThrows(UsernameAlreadyExistsException.class,
                () -> authenticationService.register(credentials));
    }

    /**
      * Check the {@link AuthenticationService#authenticate(Credentials)} method
      */
    @Test
    void login_mustReturnJwtToken() {
        Credentials credentials = Credentials.builder()
                .username("test")
                .password("test123")
                .build();
        User user = User.builder()
                .username("test")
                .password("test123")
                .build();
        when(customUserDetailsService.loadUserByUsername("test")).thenReturn(user);
        when(jwtService.generateToken(user)).thenReturn("jwt-token");
        AuthenticationResponse authResponse = authenticationService.authenticate(credentials);
        assertNotNull(authResponse);
        assertEquals("jwt-token", authResponse.token());
        log.info("The user has been successfully authenticated, and the JWT token has been sent to him.");
    }
}
