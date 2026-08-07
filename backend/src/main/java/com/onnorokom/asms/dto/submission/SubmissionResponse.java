package com.onnorokom.asms.dto.submission;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
public class SubmissionResponse {
    private Long id;
    private Long assignmentId;
    private String assignmentTitle;
    private Long studentId;
    private String studentName;
    private String content;
    private LocalDateTime submittedAt;
    private LocalDateTime updatedAt;
    private String status;
    private BigDecimal marksObtained;
    private BigDecimal maxMarks;
    private String feedback;
    private LocalDateTime gradedAt;
}
