package com.onnorokom.asms.dto.user;

import com.onnorokom.asms.entity.Role;
import lombok.Data;

@Data
public class UserResponse {
    private Long id;
    private String fullName;
    private String email;
    private Role role;
    private boolean active;
    private Long classId;
    private String className;
}
