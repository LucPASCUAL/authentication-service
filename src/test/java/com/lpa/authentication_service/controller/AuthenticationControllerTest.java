package com.lpa.authentication_service.controller;

import com.lpa.authentication_service.configuration.SecurityConfiguration;
import com.lpa.authentication_service.model.AuthenticationResponse;
import com.lpa.authentication_service.model.Credentials;
import com.lpa.authentication_service.model.dto.UserDto;
import com.lpa.authentication_service.security.jwt.JwtAuthenticationFilter;
import com.lpa.authentication_service.service.security.AuthenticationService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import utils.TestUtils;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(controllers = AuthenticationController.class)
@Import(SecurityConfiguration.class)
class AuthenticationControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private AuthenticationService authService;

    @MockitoBean
    private JwtAuthenticationFilter jwtAuthFilter;

    @MockitoBean
    UserDetailsService userDetailsService;

    @Test
    void checkRegistration_mustReturnUserCreated() throws Exception {
        String credentialsBody= TestUtils.loadJson("credentials-mock.json");
        Credentials credentialsMock = TestUtils.mappeBody(credentialsBody, Credentials.class);
        UserDto userDtoMock = TestUtils.getMock("user-dto-mock.json", UserDto.class);

        when(authService.register(credentialsMock)).thenReturn(userDtoMock);
        mockMvc.perform(post("/api/auth/register")
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(credentialsBody))
                .andExpect(status().isOk()); //200 instead of 201 because we are not in an HTTP context
    }

    @Test
    void checkLogin_mustReturnJwtToken() throws Exception {
        String credentialsBody= TestUtils.loadJson("credentials-mock.json");
        Credentials credentialsMock = TestUtils.mappeBody(credentialsBody, Credentials.class);
        AuthenticationResponse authenticationResponse = TestUtils.getMock("authentication-response-mock.json", AuthenticationResponse.class);

        when(authService.authenticate(credentialsMock)).thenReturn(authenticationResponse);
        mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(credentialsBody))
                .andExpect(status().isOk()); //200 instead of 201 because we are not in an HTTP context
    }
}
