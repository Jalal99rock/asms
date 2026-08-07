package com.onnorokom.asms.dto.submission;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class CreateSubmissionRequest {
    @NotNull
    private Long assignmentId;

    @NotBlank
    private String content;
}
