
package com.contactmanagement.backend.auth;

import com.contactmanagement.backend.user.User;
import com.contactmanagement.backend.user.UserRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;

    public AuthService(
            UserRepository userRepository,
            PasswordEncoder passwordEncoder,
            JwtService jwtService) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
    }

    @Transactional
    public AuthResponse register(RegisterRequest request) {

        if ((request.getEmail() == null || request.getEmail().isBlank())
                && (request.getPhone() == null || request.getPhone().isBlank())) {
            throw new IllegalArgumentException("Email or phone number is required");
        }

        String email = normalize(request.getEmail());
        String phone = normalize(request.getPhone());

        if (email != null && userRepository.existsByEmail(email)) {
            throw new IllegalArgumentException("Email is already registered");
        }

        if (phone != null && userRepository.existsByPhone(phone)) {
            throw new IllegalArgumentException("Phone number is already registered");
        }

        User user = new User();
        user.setFullName(request.getFullName().trim());
        user.setEmail(email);
        user.setPhone(phone);
        user.setPassword(passwordEncoder.encode(request.getPassword()));

        User savedUser = userRepository.save(user);

        String identifier = email != null ? email : phone;
        String token = jwtService.generateToken(identifier);

        return new AuthResponse(
                "Registration successful",
                token,
                savedUser.getId(),
                savedUser.getFullName()
        );
    }

    public AuthResponse login(LoginRequest request) {

        String identifier = request.getIdentifier().trim().toLowerCase();

        User user = userRepository.findByEmail(identifier)
                .or(() -> userRepository.findByPhone(identifier))
                .orElseThrow(() ->
                        new IllegalArgumentException("Invalid email/phone or password"));

        if (!passwordEncoder.matches(request.getPassword(), user.getPassword())) {
            throw new IllegalArgumentException("Invalid email/phone or password");
        }

        String token = jwtService.generateToken(identifier);

        return new AuthResponse(
                "Login successful",
                token,
                user.getId(),
                user.getFullName()
        );
    }

    private String normalize(String value) {
        if (value == null || value.isBlank()) {
            return null;
        }
        return value.trim().toLowerCase();
    }
}
