package com.onnorokom.asms.serviceImpl;

import com.onnorokom.asms.dto.auth.LoginRequest;
import com.onnorokom.asms.dto.auth.LoginResponse;
import com.onnorokom.asms.entity.User;
import com.onnorokom.asms.helper.APIResponse;
import com.onnorokom.asms.repository.UserRepository;
import com.onnorokom.asms.security.JwtService;
import com.onnorokom.asms.service.AuthService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
@Slf4j
@RequiredArgsConstructor
public class AuthServiceImpl implements AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;

    @Override
    public ResponseEntity<APIResponse<LoginResponse>> login(LoginRequest request) {
        User user = userRepository.findByEmail(request.getEmail())
                .orElseThrow(() -> new BadCredentialsException("Invalid email or password"));

        if (!user.isActive()) {
            throw new BadCredentialsException("This account has been deactivated");
        }

        if (!passwordEncoder.matches(request.getPassword(), user.getPasswordHash())) {
            log.warn("Failed login attempt for email={}", request.getEmail());
            throw new BadCredentialsException("Invalid email or password");
        }

        String token = jwtService.generateToken(user.getEmail(), user.getId(), user.getRole().name());
        log.info("User {} (role={}) logged in successfully", user.getEmail(), user.getRole());

        LoginResponse response = new LoginResponse(
                token, user.getId(), user.getFullName(), user.getEmail(), user.getRole().name());

        return ResponseEntity.ok(APIResponse.of(true, HttpStatus.OK.value(), "Login successful", response));
    }
}
