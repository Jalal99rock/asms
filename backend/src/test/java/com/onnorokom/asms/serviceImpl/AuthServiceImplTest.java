package com.onnorokom.asms.serviceImpl;

import com.onnorokom.asms.dto.auth.LoginRequest;
import com.onnorokom.asms.dto.auth.LoginResponse;
import com.onnorokom.asms.entity.Role;
import com.onnorokom.asms.entity.User;
import com.onnorokom.asms.helper.APIResponse;
import com.onnorokom.asms.repository.UserRepository;
import com.onnorokom.asms.security.JwtService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AuthServiceImplTest {

    @Mock
    private UserRepository userRepository;
    @Mock
    private PasswordEncoder passwordEncoder;
    @Mock
    private JwtService jwtService;

    @InjectMocks
    private AuthServiceImpl authService;

    private User activeTeacher;

    @BeforeEach
    void setUp() {
        activeTeacher = User.builder()
                .id(2L)
                .fullName("Jane Teacher")
                .email("teacher@asms.com")
                .passwordHash("hashed-password")
                .role(Role.TEACHER)
                .active(true)
                .build();
    }

    private LoginRequest loginRequest(String email, String password) {
        LoginRequest request = new LoginRequest();
        request.setEmail(email);
        request.setPassword(password);
        return request;
    }

    @Test
    void login_succeedsWithValidCredentials() {
        LoginRequest request = loginRequest("teacher@asms.com", "Teacher@123");
        when(userRepository.findByEmail("teacher@asms.com")).thenReturn(Optional.of(activeTeacher));
        when(passwordEncoder.matches("Teacher@123", "hashed-password")).thenReturn(true);
        when(jwtService.generateToken("teacher@asms.com", 2L, "TEACHER")).thenReturn("signed-jwt-token");

        ResponseEntity<APIResponse<LoginResponse>> result = authService.login(request);
        LoginResponse response = result.getBody().getData();

        assertThat(result.getStatusCode().is2xxSuccessful()).isTrue();
        assertThat(response.getToken()).isEqualTo("signed-jwt-token");
        assertThat(response.getRole()).isEqualTo("TEACHER");
        assertThat(response.getEmail()).isEqualTo("teacher@asms.com");
    }

    @Test
    void login_rejectsUnknownEmail() {
        LoginRequest request = loginRequest("ghost@asms.com", "whatever");
        when(userRepository.findByEmail("ghost@asms.com")).thenReturn(Optional.empty());

        assertThatThrownBy(() -> authService.login(request))
                .isInstanceOf(BadCredentialsException.class);
    }

    @Test
    void login_rejectsWrongPassword() {
        LoginRequest request = loginRequest("teacher@asms.com", "wrong-password");
        when(userRepository.findByEmail("teacher@asms.com")).thenReturn(Optional.of(activeTeacher));
        when(passwordEncoder.matches("wrong-password", "hashed-password")).thenReturn(false);

        assertThatThrownBy(() -> authService.login(request))
                .isInstanceOf(BadCredentialsException.class);

        verify(jwtService, never()).generateToken(anyString(), anyLong(), anyString());
    }

    @Test
    void login_rejectsDeactivatedAccount() {
        activeTeacher.setActive(false);
        LoginRequest request = loginRequest("teacher@asms.com", "Teacher@123");
        when(userRepository.findByEmail("teacher@asms.com")).thenReturn(Optional.of(activeTeacher));

        assertThatThrownBy(() -> authService.login(request))
                .isInstanceOf(BadCredentialsException.class)
                .hasMessageContaining("deactivated");

        verify(passwordEncoder, never()).matches(anyString(), anyString());
    }
}
