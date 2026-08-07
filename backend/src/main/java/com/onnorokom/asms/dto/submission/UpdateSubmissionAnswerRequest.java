package com.onnorokom.asms.dto.submission;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class UpdateSubmissionAnswerRequest {
    @NotBlank
    private String content;
}
