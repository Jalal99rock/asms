package com.onnorokom.asms.service;

import com.onnorokom.asms.dto.user.CreateUserRequest;
import com.onnorokom.asms.dto.user.UpdateUserRequest;
import com.onnorokom.asms.dto.user.UserResponse;
import com.onnorokom.asms.entity.Role;
import com.onnorokom.asms.helper.APIResponse;
import org.springframework.http.ResponseEntity;

import java.util.List;

public interface UserService {
    ResponseEntity<APIResponse<UserResponse>> createUser(CreateUserRequest request);
    ResponseEntity<APIResponse<UserResponse>> updateUser(Long id, UpdateUserRequest request);
    ResponseEntity<APIResponse<String>> deleteUser(Long id);
    ResponseEntity<APIResponse<UserResponse>> getUser(Long id);
    ResponseEntity<APIResponse<List<UserResponse>>> listUsers(Role role);
}
