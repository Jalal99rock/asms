package com.onnorokom.asms.controller;

import com.onnorokom.asms.constant.APIRouteList;
import com.onnorokom.asms.dto.auth.LoginRequest;
import com.onnorokom.asms.dto.auth.LoginResponse;
import com.onnorokom.asms.helper.APIResponse;
import com.onnorokom.asms.service.AuthService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping(APIRouteList.AUTH_BASE)
@RequiredArgsConstructor
@Tag(name = "Auth", description = "Authentication endpoints")
public class AuthController {

    private final AuthService authService;

    @RequestMapping(value = APIRouteList.AUTH_LOGIN, method = RequestMethod.POST)
    @Operation(summary = "Login with email and password, returns a JWT")
    public ResponseEntity<APIResponse<LoginResponse>> login(@Valid @RequestBody LoginRequest request) {
        return authService.login(request);
    }
}
