package com.onnorokom.asms.dto.academic;

import lombok.Data;

@Data
public class TeacherAssignmentResponse {
    private Long id;
    private Long teacherId;
    private String teacherName;
    private Long subjectId;
    private String subjectName;
    private Long classId;
    private String className;
}
