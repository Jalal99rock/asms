package com.onnorokom.asms.controller;

import com.onnorokom.asms.constant.APIRouteList;
import com.onnorokom.asms.dto.submission.*;
import com.onnorokom.asms.helper.APIResponse;
import com.onnorokom.asms.security.CurrentUserProvider;
import com.onnorokom.asms.service.SubmissionService;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping(APIRouteList.SUBMISSION_BASE)   // = "/api"
@RequiredArgsConstructor
@Tag(name = "Submissions", description = "Student submissions, teacher grading and feedback")
public class SubmissionController {

    private final SubmissionService submissionService;
    private final CurrentUserProvider currentUserProvider;

    @PostMapping(APIRouteList.SUBMISSION_SAVE)   // POST /api/submissions
    public ResponseEntity<APIResponse<SubmissionResponse>> submit(@Valid @RequestBody CreateSubmissionRequest request) {
        return submissionService.submit(currentUserProvider.get(), request);
    }

    @PutMapping(APIRouteList.SUBMISSION_UPDATE_ANSWER)   // PUT /api/submissions/{id}/answer
    public ResponseEntity<APIResponse<SubmissionResponse>> updateAnswer(
            @PathVariable Long id,
            @Valid @RequestBody UpdateSubmissionAnswerRequest request) {
        return submissionService.updateAnswer(currentUserProvider.get(), id, request);
    }

    @PutMapping(APIRouteList.SUBMISSION_GRADE)   // PUT /api/submissions/{id}/grade
    public ResponseEntity<APIResponse<SubmissionResponse>> grade(
            @PathVariable Long id,
            @Valid @RequestBody GradeSubmissionRequest request) {
        return submissionService.grade(currentUserProvider.get(), id, request);
    }

    @PutMapping(APIRouteList.SUBMISSION_UPDATE_STATUS)   // PUT /api/submissions/{id}/status
    public ResponseEntity<APIResponse<SubmissionResponse>> updateStatus(
            @PathVariable Long id,
            @Valid @RequestBody UpdateSubmissionStatusRequest request) {
        return submissionService.updateStatus(currentUserProvider.get(), id, request);
    }

    @GetMapping(APIRouteList.SUBMISSION_LIST_FOR_ASSIGNMENT)   // GET /api/assignments/{assignmentId}/submissions
    public ResponseEntity<APIResponse<List<SubmissionResponse>>> listForAssignment(@PathVariable Long assignmentId) {
        return submissionService.listForAssignment(currentUserProvider.get(), assignmentId);
    }

    @GetMapping(APIRouteList.SUBMISSION_LIST_MINE)   // GET /api/submissions/mine
    public ResponseEntity<APIResponse<List<SubmissionResponse>>> listMine() {
        return submissionService.listMySubmissions(currentUserProvider.get());
    }
}