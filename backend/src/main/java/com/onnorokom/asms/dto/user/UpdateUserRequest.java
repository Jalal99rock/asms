package com.onnorokom.asms.dto.user;

import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class UpdateUserRequest {
    @Size(max = 150)
    private String fullName;

    private Boolean active;

    private Long classId;
}
