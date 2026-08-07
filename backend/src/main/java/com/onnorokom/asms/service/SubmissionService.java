package com.onnorokom.asms.service;

import com.onnorokom.asms.dto.submission.*;
import com.onnorokom.asms.entity.Submission;
import com.onnorokom.asms.helper.APIResponse;
import com.onnorokom.asms.security.UserPrincipal;
import org.springframework.http.ResponseEntity;

import java.util.List;

public interface SubmissionService {
    ResponseEntity<APIResponse<SubmissionResponse>> submit(UserPrincipal principal, CreateSubmissionRequest request);
    ResponseEntity<APIResponse<SubmissionResponse>> updateAnswer(UserPrincipal principal, Long submissionId, UpdateSubmissionAnswerRequest request);
    ResponseEntity<APIResponse<SubmissionResponse>> grade(UserPrincipal principal, Long submissionId, GradeSubmissionRequest request);
    ResponseEntity<APIResponse<SubmissionResponse>> updateStatus(UserPrincipal principal, Long submissionId, UpdateSubmissionStatusRequest request);
    ResponseEntity<APIResponse<List<SubmissionResponse>>> listForAssignment(UserPrincipal principal, Long assignmentId);
    ResponseEntity<APIResponse<List<SubmissionResponse>>> listMySubmissions(UserPrincipal principal);
    List<SubmissionResponse> getSubmissionsForAssignment(Long assignmentId);
    List<SubmissionResponse> findByAssignmentId(Long assignmentId);
}
