package com.onnorokom.asms.dto.assignment;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Future;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
public class CreateAssignmentRequest {
    @NotBlank @Size(max = 200)
    private String title;

    private String description;

    @NotNull
    private Long subjectId;

    @NotNull @Future(message = "Deadline must be in the future")
    private LocalDateTime deadline;

    @NotNull @DecimalMin(value = "1.0")
    private BigDecimal maxMarks;

    private boolean publish;
}
