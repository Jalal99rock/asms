package com.onnorokom.asms.dto.assignment;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
public class AssignmentResponse {
    private Long id;
    private String title;
    private String description;
    private Long subjectId;
    private String subjectName;
    private Long classId;
    private String className;
    private Long teacherId;
    private String teacherName;
    private LocalDateTime deadline;
    private BigDecimal maxMarks;
    private String status;
    private LocalDateTime createdAt;
}
