package com.onnorokom.asms.serviceImpl;

import com.onnorokom.asms.dto.academic.TeacherAssignmentRequest;
import com.onnorokom.asms.dto.academic.TeacherAssignmentResponse;
import com.onnorokom.asms.entity.Role;
import com.onnorokom.asms.entity.Subject;
import com.onnorokom.asms.entity.TeacherSubjectAssignment;
import com.onnorokom.asms.entity.User;
import com.onnorokom.asms.exception.domain.BadRequestException;
import com.onnorokom.asms.exception.domain.DuplicateResourceException;
import com.onnorokom.asms.exception.domain.ResourceNotFoundException;
import com.onnorokom.asms.helper.APIResponse;
import com.onnorokom.asms.repository.SubjectRepository;
import com.onnorokom.asms.repository.TeacherSubjectAssignmentRepository;
import com.onnorokom.asms.repository.UserRepository;
import com.onnorokom.asms.service.TeacherAssignmentService;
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
public class TeacherAssignmentServiceImpl implements TeacherAssignmentService {

    private final TeacherSubjectAssignmentRepository teacherSubjectAssignmentRepository;
    private final UserRepository userRepository;
    private final SubjectRepository subjectRepository;

    @Override
    @Transactional
    public ResponseEntity<APIResponse<TeacherAssignmentResponse>> assignTeacher(TeacherAssignmentRequest request) {
        User teacher = userRepository.findById(request.getTeacherId())
                .orElseThrow(() -> new ResourceNotFoundException("Teacher not found: " + request.getTeacherId()));
        if (teacher.getRole() != Role.TEACHER) {
            throw new BadRequestException("User " + teacher.getId() + " is not a TEACHER");
        }

        Subject subject = subjectRepository.findById(request.getSubjectId())
                .orElseThrow(() -> new ResourceNotFoundException("Subject not found: " + request.getSubjectId()));

        if (teacherSubjectAssignmentRepository.existsByTeacher_IdAndSubject_Id(teacher.getId(), subject.getId())) {
            throw new DuplicateResourceException("Teacher is already assigned to this subject");
        }

        TeacherSubjectAssignment assignment = TeacherSubjectAssignment.builder()
                .teacher(teacher)
                .subject(subject)
                .build();
        assignment = teacherSubjectAssignmentRepository.save(assignment);
        log.info("Assigned teacher id={} to subject id={}", teacher.getId(), subject.getId());

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(APIResponse.of(true, HttpStatus.CREATED.value(), "Teacher assigned successfully", toResponse(assignment)));
    }

    @Override
    @Transactional
    public ResponseEntity<APIResponse<List<TeacherAssignmentResponse>>> listAssignmentsForTeacher(Long teacherId) {
        List<TeacherAssignmentResponse> response = teacherSubjectAssignmentRepository.findByTeacher_Id(teacherId).stream()
                .map(this::toResponse)
                .toList();
        return ResponseEntity.ok(APIResponse.of(true, HttpStatus.OK.value(), "Teacher assignments fetched successfully", response));
    }

    private TeacherAssignmentResponse toResponse(TeacherSubjectAssignment a) {
        TeacherAssignmentResponse response = new TeacherAssignmentResponse();
        response.setId(a.getId());
        response.setTeacherId(a.getTeacher().getId());
        response.setTeacherName(a.getTeacher().getFullName());
        response.setSubjectId(a.getSubject().getId());
        response.setSubjectName(a.getSubject().getName());
        response.setClassId(a.getSubject().getSchoolClass().getId());
        response.setClassName(a.getSubject().getSchoolClass().getName());
        return response;
    }
}
