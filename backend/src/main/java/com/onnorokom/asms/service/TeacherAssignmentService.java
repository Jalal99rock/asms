package com.onnorokom.asms.service;

import com.onnorokom.asms.dto.academic.TeacherAssignmentRequest;
import com.onnorokom.asms.dto.academic.TeacherAssignmentResponse;
import com.onnorokom.asms.helper.APIResponse;
import org.springframework.http.ResponseEntity;

import java.util.List;

public interface TeacherAssignmentService {
    ResponseEntity<APIResponse<TeacherAssignmentResponse>> assignTeacher(TeacherAssignmentRequest request);
    ResponseEntity<APIResponse<List<TeacherAssignmentResponse>>> listAssignmentsForTeacher(Long teacherId);
}
