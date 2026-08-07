package com.onnorokom.asms.dto.academic;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class TeacherAssignmentRequest {
    @NotNull
    private Long teacherId;

    @NotNull
    private Long subjectId;
}
