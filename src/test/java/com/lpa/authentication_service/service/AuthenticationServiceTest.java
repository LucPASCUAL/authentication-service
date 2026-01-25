package com.lpa.authentication_service.service;

import com.lpa.authentication_service.exception.UsernameAlreadyExistsException;
import com.lpa.authentication_service.exception.role.RoleNotFoundException;
import com.lpa.authentication_service.model.AuthenticationResponse;
import com.lpa.authentication_service.model.Credentials;
import com.lpa.authentication_service.model.dto.UserDto;
import com.lpa.authentication_service.model.entity.Role;
import com.lpa.authentication_service.model.entity.User;
import com.lpa.authentication_service.model.enums.RoleEnum;
import com.lpa.authentication_service.model.mapper.UserMapper;
import com.lpa.authentication_service.repository.RoleRepository;
import com.lpa.authentication_service.repository.UserRepository;
import com.lpa.authentication_service.service.security.AuthenticationService;
import com.lpa.authentication_service.service.security.CustomUserDetailsService;
import com.lpa.authentication_service.service.security.JwtService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.crypto.password.PasswordEncoder;
import utils.TestUtils;

import java.io.IOException;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

/**
  * Unit tests for {@link AuthenticationService}
  */
@ExtendWith(MockitoExtension.class)
class AuthenticationServiceTest {

    @Mock
    private CustomUserDetailsService customUserDetailsService;

    @Mock
    private JwtService jwtService;

    @Mock
    private UserRepository userRepository;

    @Mock
    private RoleRepository roleRepository;

    @Mock
    private UserMapper userMapper;

    @Mock
    private AuthenticationManager authManager;

    @Mock
    private PasswordEncoder passwordEncoder;


    @InjectMocks
    private AuthenticationService authenticationService;

    private final Role userRole = Role.builder()
            .name(RoleEnum.ROLE_USER.name())
            .build();

    /**
      * Check the {@link AuthenticationService#register(Credentials)} method when credentials are validated
      *
      * @throws UsernameAlreadyExistsException when user already exists in the database (new thrown here)
      * @throws RoleNotFoundException when role not found in database (never thrown here)
      */
    @Test
    void register_whenUserDoesNotExist_thenReturnUserCreated() throws UsernameAlreadyExistsException, RoleNotFoundException, IOException {
        Credentials credentialsMock = TestUtils.getMock("credentials-mock.json", Credentials.class);
        User userCreatedMock = TestUtils.getMock("user-entity-mock.json", User.class);
        UserDto userDtoMock = TestUtils.getMock("user-dto-mock.json", UserDto.class);

        when(roleRepository.findByNameIgnoreCase(RoleEnum.ROLE_USER.name()))
                .thenReturn(Optional.of(userRole));
        when(passwordEncoder.encode(credentialsMock.password())).thenReturn("password-hashed");
        when(userRepository.save(any(User.class))).thenReturn(userCreatedMock);
        when(userMapper.toDto(any(User.class))).thenReturn(userDtoMock);
        UserDto userDto = authenticationService.register(credentialsMock);
        assertNotNull(userDto);
        assertEquals(userCreatedMock.getUsername(), userDto.username());
    }

    /**
      * Check the {@link AuthenticationService#register(Credentials)} method where user already exists in the database
      */
    @Test
    void register_whenUserAlreadyExists_mustThrowUsernameAlreadyExistsException() throws IOException {
        Credentials credentialsMock = TestUtils.getMock("credentials-mock.json", Credentials.class);

        when(roleRepository.findByNameIgnoreCase(RoleEnum.ROLE_USER.name()))
                .thenReturn(Optional.of(userRole));
        when(passwordEncoder.encode(credentialsMock.password())).thenReturn("password-hashed");
        doThrow(new DataIntegrityViolationException("duplicate key"))
                .when(userRepository)
                .save(any(User.class));
        assertThrows(UsernameAlreadyExistsException.class,
                () -> authenticationService.register(credentialsMock));
    }

    /**
      * Check the {@link AuthenticationService#authenticate(Credentials)} method
      */
    @Test
    void login_mustReturnJwtToken() throws IOException {
        Credentials credentialsMock = TestUtils.getMock("credentials-mock.json", Credentials.class);
        User userMock = TestUtils.getMock("user-entity-mock.json", User.class);

        when(customUserDetailsService.loadUserByUsername(credentialsMock.username())).thenReturn(userMock);
        when(jwtService.generateToken(userMock)).thenReturn("jwt-token");
        AuthenticationResponse authResponse = authenticationService.authenticate(credentialsMock);
        assertNotNull(authResponse);
        assertEquals("jwt-token", authResponse.token());
    }

}
