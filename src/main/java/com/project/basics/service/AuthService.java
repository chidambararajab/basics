package com.project.basics.service;

import com.project.basics.dto.AuthResponse;
import com.project.basics.dto.GoogleLoginRequest;
import com.project.basics.dto.LoginRequest;
import com.project.basics.dto.SignupRequest;
import com.project.basics.entity.User;
import com.project.basics.exception.InvalidCredentialsException;
import com.project.basics.mapper.UserMapper;
import com.project.basics.repository.UserRepository;
import com.project.basics.security.TokenUtil;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final TokenUtil tokenUtil;
    private final UserMapper userMapper;

    public AuthService(UserRepository userRepository,
                       PasswordEncoder passwordEncoder,
                       TokenUtil tokenUtil,
                       UserMapper userMapper) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.tokenUtil = tokenUtil;
        this.userMapper = userMapper;
    }

    public AuthResponse signup(SignupRequest request) {
        if (userRepository.existsByEmail(request.getEmail())) {
            throw new IllegalArgumentException("Email is already registered: " + request.getEmail());
        }

        User user = userMapper.toEntity(request);
        user.setPassword(passwordEncoder.encode(request.getPassword()));
        User savedUser = userRepository.save(user);

        String token = tokenUtil.generateToken(savedUser.getEmail());
        return new AuthResponse(token, savedUser.getEmail(), savedUser.getRole().name());
    }

    public AuthResponse login(LoginRequest request) {
        User user = userRepository.findByEmail(request.getEmail())
                .orElseThrow(InvalidCredentialsException::new);

        if (!passwordEncoder.matches(request.getPassword(), user.getPassword())) {
            throw new InvalidCredentialsException();
        }

        String token = tokenUtil.generateToken(user.getEmail());
        return new AuthResponse(token, user.getEmail(), user.getRole().name());
    }

    public AuthResponse googleLogin(GoogleLoginRequest request) {
        // Simulate Google OAuth: find existing user or create one with GOOGLE provider
        User user = userRepository.findByEmail(request.getEmail())
                .orElseGet(() -> {
                    User newUser = new User(
                            extractNameFromEmail(request.getEmail()),
                            request.getEmail(),
                            passwordEncoder.encode(java.util.UUID.randomUUID().toString()), // random pw — no local login
                            User.Provider.GOOGLE,
                            User.Role.USER
                    );
                    return userRepository.save(newUser);
                });

        String token = tokenUtil.generateToken(user.getEmail());
        return new AuthResponse(token, user.getEmail(), user.getRole().name());
    }

    public void logout(String token) {
        tokenUtil.invalidateToken(token);
    }

    // Derives a display name from email (e.g. "john.doe@gmail.com" -> "john.doe")
    private String extractNameFromEmail(String email) {
        return email.contains("@") ? email.substring(0, email.indexOf('@')) : email;
    }
}
