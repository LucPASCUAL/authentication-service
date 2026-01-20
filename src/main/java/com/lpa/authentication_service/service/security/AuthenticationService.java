package com.lpa.authentication_service.service.security;

import com.lpa.authentication_service.exception.role.RoleNotFoundException;
import com.lpa.authentication_service.exception.UsernameAlreadyExistsException;
import com.lpa.authentication_service.model.AuthenticationResponse;
import com.lpa.authentication_service.model.Credentials;
import com.lpa.authentication_service.model.entity.Role;
import com.lpa.authentication_service.model.entity.User;
import com.lpa.authentication_service.model.enums.RoleEnum;
import com.lpa.authentication_service.repository.RoleRepository;
import com.lpa.authentication_service.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.Set;

@Service
@RequiredArgsConstructor
public class AuthenticationService {

    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final AuthenticationManager authenticationManager;
    private final PasswordEncoder passwordEncoder;
    private final CustomUserDetailsService customUserDetailsService;
    private final JwtService jwtService;

    public AuthenticationResponse register(Credentials credentials) throws RoleNotFoundException, UsernameAlreadyExistsException {
        Role userRole = roleRepository.findByNameIgnoreCase(RoleEnum.ROLE_USER.name())
                .orElseThrow(() -> new RoleNotFoundException(RoleEnum.ROLE_USER.name())
                );
        User user = User.builder()
                .username(credentials.username())
                .password(passwordEncoder.encode(credentials.password()))
                .roles(Set.of(userRole))
                .isEnable(true)
                .build();
        try {
            userRepository.save(user);

        } catch (DataIntegrityViolationException _) {
            throw new UsernameAlreadyExistsException(credentials.username());
        }
        String jwtToken = jwtService.generateToken(user);
        return AuthenticationResponse.builder()
                .token(jwtToken)
                .build();
    }

    public AuthenticationResponse authenticate(Credentials credentials) {
        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(
                        credentials.username(),
                        credentials.password()
                )
        );
        UserDetails user = customUserDetailsService.loadUserByUsername(credentials.username());
        String jwtToken = jwtService.generateToken(user);
        return AuthenticationResponse.builder()
                .token(jwtToken)
                .build();
    }
}
