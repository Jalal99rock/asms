package com.onnorokom.asms.serviceImpl;

import com.onnorokom.asms.dto.submission.*;
import com.onnorokom.asms.entity.*;
import com.onnorokom.asms.exception.domain.BadRequestException;
import com.onnorokom.asms.exception.domain.DuplicateResourceException;
import com.onnorokom.asms.exception.domain.ForbiddenOperationException;
import com.onnorokom.asms.exception.domain.ResourceNotFoundException;
import com.onnorokom.asms.helper.APIResponse;
import com.onnorokom.asms.repository.AssignmentRepository;
import com.onnorokom.asms.repository.SubmissionRepository;
import com.onnorokom.asms.repository.UserRepository;
import com.onnorokom.asms.security.UserPrincipal;
import com.onnorokom.asms.service.SubmissionService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
@Slf4j
@RequiredArgsConstructor
public class SubmissionServiceImpl implements SubmissionService {

    private final SubmissionRepository submissionRepository;
    private final AssignmentRepository assignmentRepository;
    private final UserRepository userRepository;

    // ----- Student actions -----

    @Override
    @Transactional
    public ResponseEntity<APIResponse<SubmissionResponse>> submit(UserPrincipal principal, CreateSubmissionRequest request) {
        User student = userRepository.findById(principal.id())
                .orElseThrow(() -> new ResourceNotFoundException("Student not found"));

        Assignment assignment = assignmentRepository.findById(request.getAssignmentId())
                .orElseThrow(() -> new ResourceNotFoundException("Assignment not found: " + request.getAssignmentId()));

        validateStudentCanAccessAssignment(student, assignment);

        if (submissionRepository.existsByAssignment_IdAndStudent_Id(assignment.getId(), student.getId())) {
            throw new DuplicateResourceException("You have already submitted this assignment. Use update instead.");
        }

        boolean isLate = LocalDateTime.now().isAfter(assignment.getDeadline());

        Submission submission = Submission.builder()
                .assignment(assignment)
                .student(student)
                .content(request.getContent())
                .status(isLate ? SubmissionStatus.LATE : SubmissionStatus.SUBMITTED)
                .build();

        submission = submissionRepository.save(submission);
        log.info("Student id={} submitted assignment id={} (late={})", student.getId(), assignment.getId(), isLate);

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(APIResponse.of(true, HttpStatus.CREATED.value(), "Submission recorded successfully", toResponse(submission)));
    }

    @Override
    @Transactional
    public ResponseEntity<APIResponse<SubmissionResponse>> updateAnswer(UserPrincipal principal, Long submissionId, UpdateSubmissionAnswerRequest request) {
        Submission submission = submissionRepository.findById(submissionId)
                .orElseThrow(() -> new ResourceNotFoundException("Submission not found: " + submissionId));

        if (!submission.getStudent().getId().equals(principal.id())) {
            throw new ForbiddenOperationException("You can only update your own submission");
        }

        if (submission.getStatus() == SubmissionStatus.GRADED) {
            throw new ForbiddenOperationException("A graded submission can no longer be updated");
        }

        Assignment assignment = submission.getAssignment();
        if (LocalDateTime.now().isAfter(assignment.getDeadline())) {
            throw new ForbiddenOperationException("The deadline has passed; this submission can no longer be updated");
        }

        submission.setContent(request.getContent());
        submission = submissionRepository.save(submission);
        log.info("Student id={} updated submission id={}", principal.id(), submissionId);

        return ResponseEntity.ok(APIResponse.of(true, HttpStatus.OK.value(), "Submission updated successfully", toResponse(submission)));
    }

    // ----- Teacher actions -----

    @Override
    @Transactional
    public ResponseEntity<APIResponse<SubmissionResponse>> grade(UserPrincipal principal, Long submissionId, GradeSubmissionRequest request) {
        Submission submission = getSubmissionOwnedByTeacher(principal, submissionId);

        if (request.getMarksObtained().compareTo(submission.getAssignment().getMaxMarks()) > 0) {
            throw new BadRequestException("Marks obtained cannot exceed the assignment's max marks");
        }

        submission.setMarksObtained(request.getMarksObtained());
        submission.setFeedback(request.getFeedback());
        submission.setStatus(SubmissionStatus.GRADED);
        submission.setCreatedAt(LocalDateTime.now());

        submission = submissionRepository.save(submission);
        log.info("Teacher id={} graded submission id={} marks={}", principal.id(), submissionId, request.getMarksObtained());

        return ResponseEntity.ok(APIResponse.of(true, HttpStatus.OK.value(), "Submission graded successfully", toResponse(submission)));
    }

    @Override
    @Transactional
    public ResponseEntity<APIResponse<SubmissionResponse>> updateStatus(UserPrincipal principal, Long submissionId, UpdateSubmissionStatusRequest request) {
        Submission submission = getSubmissionOwnedByTeacher(principal, submissionId);

        SubmissionStatus status;
        try {
            status = SubmissionStatus.valueOf(request.getStatus().toUpperCase());
        } catch (IllegalArgumentException ex) {
            throw new BadRequestException("Invalid status: " + request.getStatus());
        }

        submission.setStatus(status);
        submission = submissionRepository.save(submission);
        log.info("Teacher id={} changed submission id={} status to {}", principal.id(), submissionId, status);

        return ResponseEntity.ok(APIResponse.of(true, HttpStatus.OK.value(), "Submission status updated successfully", toResponse(submission)));
    }

    // ----- Shared reads -----

    @Override
    @Transactional(readOnly = true)
    public ResponseEntity<APIResponse<List<SubmissionResponse>>> listForAssignment(UserPrincipal principal, Long assignmentId) {
        Assignment assignment = assignmentRepository.findById(assignmentId)
                .orElseThrow(() -> new ResourceNotFoundException("Assignment not found: " + assignmentId));

        Role role = Role.valueOf(principal.role());
        if (role == Role.TEACHER && !assignment.getTeacher().getId().equals(principal.id())) {
            throw new ForbiddenOperationException("You can only view submissions for your own assignments");
        }

        List<SubmissionResponse> response;
        if (role == Role.STUDENT) {
            // A student may only fetch their own submission via this endpoint's filtered result
            response = submissionRepository.findByAssignment_Id(assignmentId).stream()
                    .filter(s -> s.getStudent().getId().equals(principal.id()))
                    .map(this::toResponse)
                    .toList();
        } else {
            response = submissionRepository.findByAssignment_Id(assignmentId).stream().map(this::toResponse).toList();
        }

        return ResponseEntity.ok(APIResponse.of(true, HttpStatus.OK.value(), "Submissions fetched successfully", response));
    }

    @Override
    @Transactional
    public ResponseEntity<APIResponse<List<SubmissionResponse>>> listMySubmissions(UserPrincipal principal) {
        List<SubmissionResponse> response = submissionRepository.findByStudent_Id(principal.id()).stream()
                .map(this::toResponse).toList();
        return ResponseEntity.ok(APIResponse.of(true, HttpStatus.OK.value(), "Submissions fetched successfully", response));
    }

    // ----- helpers -----

    private void validateStudentCanAccessAssignment(User student, Assignment assignment) {
        if (assignment.getStatus() != AssignmentStatus.PUBLISHED) {
            throw new ForbiddenOperationException("This assignment is not published yet");
        }
        if (student.getSchoolClass() == null
                || !student.getSchoolClass().getId().equals(assignment.getSchoolClass().getId())) {
            throw new ForbiddenOperationException("This assignment is not assigned to your class");
        }
    }

    private Submission getSubmissionOwnedByTeacher(UserPrincipal principal, Long submissionId) {
        Submission submission = submissionRepository.findById(submissionId)
                .orElseThrow(() -> new ResourceNotFoundException("Submission not found: " + submissionId));

        if (!submission.getAssignment().getTeacher().getId().equals(principal.id())) {
            throw new ForbiddenOperationException("You can only grade submissions for your own assignments");
        }
        return submission;
    }

    @Override
    public List<SubmissionResponse> getSubmissionsForAssignment(Long assignmentId) {
        List<Submission> submissions = submissionRepository.findByAssignment_Id(assignmentId);
        return submissions.stream()
                .map(this::toResponse)
                .collect(Collectors.toList());
    }

    @Override
    public List<SubmissionResponse> findByAssignmentId(Long assignmentId) {
        List<Submission> submissions = submissionRepository.findByAssignmentId(assignmentId);
        return submissions.stream()
                .map(this::toResponse)   // method reference to the private mapper
                .collect(Collectors.toList());
    }

    private SubmissionResponse toResponse(Submission s) {
        SubmissionResponse response = new SubmissionResponse();
        response.setId(s.getId());
        response.setAssignmentId(s.getAssignment().getId());
        response.setAssignmentTitle(s.getAssignment().getTitle());
        response.setStudentId(s.getStudent().getId());
        response.setStudentName(s.getStudent().getFullName());
        response.setContent(s.getContent());
        response.setSubmittedAt(s.getSubmittedAt());
        response.setUpdatedAt(s.getUpdatedAt());
        response.setStatus(s.getStatus().name());
        response.setMarksObtained(s.getMarksObtained());
        response.setMaxMarks(s.getAssignment().getMaxMarks());
        response.setFeedback(s.getFeedback());
        response.setGradedAt(s.getCreatedAt());
        return response;
    }
}
