package com.onnorokom.asms.service;

import com.onnorokom.asms.dto.auth.LoginRequest;
import com.onnorokom.asms.dto.auth.LoginResponse;
import com.onnorokom.asms.helper.APIResponse;
import org.springframework.http.ResponseEntity;

public interface AuthService {
    ResponseEntity<APIResponse<LoginResponse>> login(LoginRequest request);
}
