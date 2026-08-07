package com.onnorokom.asms.service;

import com.onnorokom.asms.dto.assignment.AssignmentResponse;
import com.onnorokom.asms.dto.assignment.CreateAssignmentRequest;
import com.onnorokom.asms.dto.assignment.UpdateAssignmentRequest;
import com.onnorokom.asms.helper.APIResponse;
import com.onnorokom.asms.security.UserPrincipal;
import org.springframework.http.ResponseEntity;

import java.util.List;

public interface AssignmentService {
    ResponseEntity<APIResponse<AssignmentResponse>> createAssignment(UserPrincipal principal, CreateAssignmentRequest request);
    ResponseEntity<APIResponse<AssignmentResponse>> updateAssignment(UserPrincipal principal, Long assignmentId, UpdateAssignmentRequest request);
    ResponseEntity<APIResponse<String>> deleteAssignment(UserPrincipal principal, Long assignmentId);
    ResponseEntity<APIResponse<AssignmentResponse>> getAssignment(UserPrincipal principal, Long assignmentId);
    ResponseEntity<APIResponse<List<AssignmentResponse>>> listAssignments(UserPrincipal principal);
}
