package com.onnorokom.asms.serviceImpl;

import com.onnorokom.asms.dto.user.CreateUserRequest;
import com.onnorokom.asms.dto.user.UpdateUserRequest;
import com.onnorokom.asms.dto.user.UserResponse;
import com.onnorokom.asms.entity.Role;
import com.onnorokom.asms.entity.SchoolClass;
import com.onnorokom.asms.entity.User;
import com.onnorokom.asms.exception.domain.BadRequestException;
import com.onnorokom.asms.exception.domain.DuplicateResourceException;
import com.onnorokom.asms.exception.domain.ResourceNotFoundException;
import com.onnorokom.asms.helper.APIResponse;
import com.onnorokom.asms.repository.SchoolClassRepository;
import com.onnorokom.asms.repository.UserRepository;
import com.onnorokom.asms.service.UserService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.modelmapper.ModelMapper;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Slf4j
@RequiredArgsConstructor
public class UserServiceImpl implements UserService {

    private final UserRepository userRepository;
    private final SchoolClassRepository schoolClassRepository;
    private final PasswordEncoder passwordEncoder;
    private final ModelMapper modelMapper;

    @Override
    @Transactional
    public ResponseEntity<APIResponse<UserResponse>> createUser(CreateUserRequest request) {
        if (userRepository.existsByEmail(request.getEmail())) {
            throw new DuplicateResourceException("A user with email " + request.getEmail() + " already exists");
        }

        SchoolClass schoolClass = null;
        if (request.getRole() == Role.STUDENT) {
            if (request.getClassId() == null) {
                throw new BadRequestException("classId is required for a STUDENT");
            }
            schoolClass = schoolClassRepository.findById(request.getClassId())
                    .orElseThrow(() -> new ResourceNotFoundException("Class not found: " + request.getClassId()));
        }

        User user = User.builder()
                .fullName(request.getFullName())
                .email(request.getEmail())
                .passwordHash(passwordEncoder.encode(request.getPassword()))
                .role(request.getRole())
                .active(true)
                .schoolClass(schoolClass)
                .build();

        user = userRepository.save(user);
        log.info("Admin created new user id={} email={} role={}", user.getId(), user.getEmail(), user.getRole());

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(APIResponse.of(true, HttpStatus.CREATED.value(), "User created successfully", toResponse(user)));
    }

    @Override
    @Transactional
    public ResponseEntity<APIResponse<UserResponse>> updateUser(Long id, UpdateUserRequest request) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("User not found: " + id));

        if (request.getFullName() != null) {
            user.setFullName(request.getFullName());
        }
        if (request.getActive() != null) {
            user.setActive(request.getActive());
        }
        if (request.getClassId() != null) {
            SchoolClass schoolClass = schoolClassRepository.findById(request.getClassId())
                    .orElseThrow(() -> new ResourceNotFoundException("Class not found: " + request.getClassId()));
            user.setSchoolClass(schoolClass);
        }

        user = userRepository.save(user);
        log.info("Admin updated user id={}", user.getId());

        return ResponseEntity.ok(APIResponse.of(true, HttpStatus.OK.value(), "User updated successfully", toResponse(user)));
    }

    @Override
    @Transactional
    public ResponseEntity<APIResponse<String>> deleteUser(Long id) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("User not found: " + id));
        userRepository.delete(user);
        log.info("Admin deleted user id={}", id);
        return ResponseEntity.ok(APIResponse.of(true, HttpStatus.OK.value(), "User deleted successfully", null));
    }

    @Override
    public ResponseEntity<APIResponse<UserResponse>> getUser(Long id) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("User not found: " + id));
        return ResponseEntity.ok(APIResponse.of(true, HttpStatus.OK.value(), "User fetched successfully", toResponse(user)));
    }

    @Override
    @Transactional(readOnly = true)
    public ResponseEntity<APIResponse<List<UserResponse>>> listUsers(Role role) {
        List<User> users = role != null ? userRepository.findByRole(role) : userRepository.findAll();
        List<UserResponse> response = users.stream().map(this::toResponse).toList();
        return ResponseEntity.ok(APIResponse.of(true, HttpStatus.OK.value(), "Users fetched successfully", response));
    }

    private UserResponse toResponse(User user) {
        UserResponse response = modelMapper.map(user, UserResponse.class);
        if (user.getSchoolClass() != null) {
            response.setClassId(user.getSchoolClass().getId());
            response.setClassName(user.getSchoolClass().getName());
        }
        return response;
    }
}
