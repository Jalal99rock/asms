package com.onnorokom.asms.dto.academic;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class SubjectRequest {
    @NotBlank @Size(max = 150)
    private String name;

    @NotNull
    private Long classId;
}
