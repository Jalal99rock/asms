package com.onnorokom.asms.serviceImpl;

import com.onnorokom.asms.dto.assignment.AssignmentResponse;
import com.onnorokom.asms.dto.assignment.CreateAssignmentRequest;
import com.onnorokom.asms.dto.assignment.UpdateAssignmentRequest;
import com.onnorokom.asms.entity.*;
import com.onnorokom.asms.exception.domain.BadRequestException;
import com.onnorokom.asms.exception.domain.ForbiddenOperationException;
import com.onnorokom.asms.exception.domain.ResourceNotFoundException;
import com.onnorokom.asms.helper.APIResponse;
import com.onnorokom.asms.repository.AssignmentRepository;
import com.onnorokom.asms.repository.SubjectRepository;
import com.onnorokom.asms.repository.TeacherSubjectAssignmentRepository;
import com.onnorokom.asms.repository.UserRepository;
import com.onnorokom.asms.security.UserPrincipal;
import com.onnorokom.asms.service.AssignmentService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Slf4j
@RequiredArgsConstructor
public class AssignmentServiceImpl implements AssignmentService {

    private final AssignmentRepository assignmentRepository;
    private final SubjectRepository subjectRepository;
    private final TeacherSubjectAssignmentRepository teacherSubjectAssignmentRepository;
    private final UserRepository userRepository;

    @Override
    @Transactional
    public ResponseEntity<APIResponse<AssignmentResponse>> createAssignment(UserPrincipal principal, CreateAssignmentRequest request) {
        User teacher = userRepository.findById(principal.id())
                .orElseThrow(() -> new ResourceNotFoundException("Teacher not found"));

        Subject subject = subjectRepository.findById(request.getSubjectId())
                .orElseThrow(() -> new ResourceNotFoundException("Subject not found: " + request.getSubjectId()));

        // Business rule: a teacher may only create assignments for subjects they are assigned to
        if (!teacherSubjectAssignmentRepository.existsByTeacher_IdAndSubject_Id(teacher.getId(), subject.getId())) {
            throw new ForbiddenOperationException("You are not assigned to teach this subject");
        }

        Assignment assignment = Assignment.builder()
                .title(request.getTitle())
                .description(request.getDescription())
                .subject(subject)
                .schoolClass(subject.getSchoolClass())
                .teacher(teacher)
                .deadline(request.getDeadline())
                .maxMarks(request.getMaxMarks())
                .status(request.isPublish() ? AssignmentStatus.PUBLISHED : AssignmentStatus.DRAFT)
                .build();

        assignment = assignmentRepository.save(assignment);
        log.info("Teacher id={} created assignment id={} status={}", teacher.getId(), assignment.getId(), assignment.getStatus());

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(APIResponse.of(true, HttpStatus.CREATED.value(), "Assignment created successfully", toResponse(assignment)));
    }

    @Override
    @Transactional
    public ResponseEntity<APIResponse<AssignmentResponse>> updateAssignment(UserPrincipal principal, Long assignmentId, UpdateAssignmentRequest request) {
        Assignment assignment = getOwnedAssignment(principal, assignmentId);

        if (request.getTitle() != null) assignment.setTitle(request.getTitle());
        if (request.getDescription() != null) assignment.setDescription(request.getDescription());
        if (request.getDeadline() != null) assignment.setDeadline(request.getDeadline());
        if (request.getMaxMarks() != null) assignment.setMaxMarks(request.getMaxMarks());
        if (request.getStatus() != null) {
            AssignmentStatus status;
            try {
                status = AssignmentStatus.valueOf(request.getStatus().toUpperCase());
            } catch (IllegalArgumentException ex) {
                throw new BadRequestException("Invalid status: " + request.getStatus());
            }
            assignment.setStatus(status);
        }

        assignment = assignmentRepository.save(assignment);
        log.info("Teacher id={} updated assignment id={}", principal.id(), assignment.getId());

        return ResponseEntity.ok(APIResponse.of(true, HttpStatus.OK.value(), "Assignment updated successfully", toResponse(assignment)));
    }

    @Override
    @Transactional
    public ResponseEntity<APIResponse<String>> deleteAssignment(UserPrincipal principal, Long assignmentId) {
        Assignment assignment = getOwnedAssignment(principal, assignmentId);
        assignmentRepository.delete(assignment);
        log.info("Teacher id={} deleted assignment id={}", principal.id(), assignmentId);
        return ResponseEntity.ok(APIResponse.of(true, HttpStatus.OK.value(), "Assignment deleted successfully", null));
    }

    @Override
    public ResponseEntity<APIResponse<AssignmentResponse>> getAssignment(UserPrincipal principal, Long assignmentId) {
        Assignment assignment = assignmentRepository.findById(assignmentId)
                .orElseThrow(() -> new ResourceNotFoundException("Assignment not found: " + assignmentId));

        enforceVisibility(principal, assignment);
        return ResponseEntity.ok(APIResponse.of(true, HttpStatus.OK.value(), "Assignment fetched successfully", toResponse(assignment)));
    }

    /**
     * Role-aware listing:
     * - ADMIN sees everything
     * - TEACHER sees their own assignments (draft + published)
     * - STUDENT sees only PUBLISHED assignments for their own class
     */
    @Override
    @Transactional
    public ResponseEntity<APIResponse<List<AssignmentResponse>>> listAssignments(UserPrincipal principal) {
        List<AssignmentResponse> response = switch (Role.valueOf(principal.role())) {
            case ADMIN -> assignmentRepository.findAll().stream().map(this::toResponse).toList();
            case TEACHER -> assignmentRepository.findByTeacher_Id(principal.id()).stream().map(this::toResponse).toList();
            case STUDENT -> {
                User student = userRepository.findById(principal.id())
                        .orElseThrow(() -> new ResourceNotFoundException("Student not found"));
                if (student.getSchoolClass() == null) {
                    yield List.of();
                }
                yield assignmentRepository
                        .findBySchoolClass_IdAndStatus(student.getSchoolClass().getId(), AssignmentStatus.PUBLISHED)
                        .stream().map(this::toResponse).toList();
            }
        };
        return ResponseEntity.ok(APIResponse.of(true, HttpStatus.OK.value(), "Assignments fetched successfully", response));
    }

    private Assignment getOwnedAssignment(UserPrincipal principal, Long assignmentId) {
        Assignment assignment = assignmentRepository.findById(assignmentId)
                .orElseThrow(() -> new ResourceNotFoundException("Assignment not found: " + assignmentId));

        if (!assignment.getTeacher().getId().equals(principal.id())) {
            throw new ForbiddenOperationException("You can only manage your own assignments");
        }
        return assignment;
    }

    private void enforceVisibility(UserPrincipal principal, Assignment assignment) {
        Role role = Role.valueOf(principal.role());
        if (role == Role.ADMIN) return;
        if (role == Role.TEACHER) {
            if (!assignment.getTeacher().getId().equals(principal.id())) {
                throw new ForbiddenOperationException("You can only view your own assignments");
            }
            return;
        }
        // STUDENT
        User student = userRepository.findById(principal.id())
                .orElseThrow(() -> new ResourceNotFoundException("Student not found"));
        boolean sameClass = student.getSchoolClass() != null
                && student.getSchoolClass().getId().equals(assignment.getSchoolClass().getId());
        if (!sameClass || assignment.getStatus() != AssignmentStatus.PUBLISHED) {
            throw new ForbiddenOperationException("This assignment is not available to you");
        }
    }

    private AssignmentResponse toResponse(Assignment a) {
        AssignmentResponse response = new AssignmentResponse();
        response.setId(a.getId());
        response.setTitle(a.getTitle());
        response.setDescription(a.getDescription());
        response.setSubjectId(a.getSubject().getId());
        response.setSubjectName(a.getSubject().getName());
        response.setClassId(a.getSchoolClass().getId());
        response.setClassName(a.getSchoolClass().getName());
        response.setTeacherId(a.getTeacher().getId());
        response.setTeacherName(a.getTeacher().getFullName());
        response.setDeadline(a.getDeadline());
        response.setMaxMarks(a.getMaxMarks());
        response.setStatus(a.getStatus().name());
        response.setCreatedAt(a.getCreatedAt());
        return response;
    }
}
