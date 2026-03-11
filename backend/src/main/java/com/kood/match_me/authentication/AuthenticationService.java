package com.kood.match_me.authentication;

import com.kood.match_me.enums.Role;
import com.kood.match_me.exception.EmailAlreadyExistsException;
import com.kood.match_me.profile.ProfileEntity;
import com.kood.match_me.user.UserService;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import com.kood.match_me.security.JwtService;
import com.kood.match_me.user.UserEntity;
import com.kood.match_me.user.UserRepository;

import lombok.RequiredArgsConstructor;

import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
public class AuthenticationService {
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final AuthenticationManager authenticationManager;
    private final UserService userService;

    public AuthenticationResponse register(RegisterRequest request) {
        if (userRepository.existsByEmail(request.getEmail())) {
            throw new EmailAlreadyExistsException(request.getEmail());
        }

        String formattedFirstName = userService.capitalizeFirstLetterOfEachWord(request.getFirstName().trim().toLowerCase());
        String formattedLastName = userService.capitalizeFirstLetterOfEachWord(request.getLastName().trim().toLowerCase());

        ProfileEntity profile = ProfileEntity.builder()
                .firstName(formattedFirstName)
                .lastName(formattedLastName)
                .build();

        var user = UserEntity.builder()
                .email(request.getEmail())
                .password(passwordEncoder.encode(request.getPassword()))
                .profile(profile)
                .role(Role.USER)
                .createdAt(LocalDateTime.now())
                .build();

        profile.setUser(user);
        userRepository.save(user);

        var jwtToken = jwtService.generateToken(user);

        return AuthenticationResponse.builder()
                .token(jwtToken)
                .build();
    }

    public AuthenticationResponse authenticate(AuthenticationRequest request) {
        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(
                        request.getEmail(),
                        request.getPassword()));

        var user = userRepository.findByEmail(request.getEmail())
                .orElseThrow(() -> new UsernameNotFoundException(request.getEmail()));

        var jwtToken = jwtService.generateToken(user);
        return AuthenticationResponse.builder()
                .token(jwtToken)
                .build();
    }
}
