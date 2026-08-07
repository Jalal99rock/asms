package com.onnorokom.asms.serviceImpl;

import com.onnorokom.asms.dto.assignment.AssignmentResponse;
import com.onnorokom.asms.dto.assignment.CreateAssignmentRequest;
import com.onnorokom.asms.entity.*;
import com.onnorokom.asms.exception.domain.ForbiddenOperationException;
import com.onnorokom.asms.exception.domain.ResourceNotFoundException;
import com.onnorokom.asms.helper.APIResponse;
import com.onnorokom.asms.repository.AssignmentRepository;
import com.onnorokom.asms.repository.SubjectRepository;
import com.onnorokom.asms.repository.TeacherSubjectAssignmentRepository;
import com.onnorokom.asms.repository.UserRepository;
import com.onnorokom.asms.security.UserPrincipal;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.ResponseEntity;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AssignmentServiceImplTest {

    @Mock private AssignmentRepository assignmentRepository;
    @Mock private SubjectRepository subjectRepository;
    @Mock private TeacherSubjectAssignmentRepository teacherSubjectAssignmentRepository;
    @Mock private UserRepository userRepository;

    @InjectMocks
    private AssignmentServiceImpl assignmentService;

    private SchoolClass classA;
    private Subject math;
    private User teacher;
    private User student;

    @BeforeEach
    void setUp() {
        classA = SchoolClass.builder().id(1L).name("Class 10 - A").build();
        math = Subject.builder().id(10L).name("Mathematics").schoolClass(classA).build();
        teacher = User.builder().id(2L).fullName("Jane Teacher").role(Role.TEACHER).build();
        student = User.builder().id(3L).fullName("John Student").role(Role.STUDENT).schoolClass(classA).build();
    }

    private CreateAssignmentRequest createRequest() {
        CreateAssignmentRequest request = new CreateAssignmentRequest();
        request.setTitle("Algebra HW");
        request.setDescription("desc");
        request.setSubjectId(10L);
        request.setDeadline(LocalDateTime.now().plusDays(3));
        request.setMaxMarks(BigDecimal.valueOf(100));
        request.setPublish(true);
        return request;
    }

    @Test
    void createAssignment_failsWhenTeacherNotAssignedToSubject() {
        UserPrincipal principal = new UserPrincipal(2L, "teacher@asms.com", "TEACHER");
        CreateAssignmentRequest request = createRequest();

        when(userRepository.findById(2L)).thenReturn(Optional.of(teacher));
        when(subjectRepository.findById(10L)).thenReturn(Optional.of(math));
        when(teacherSubjectAssignmentRepository.existsByTeacher_IdAndSubject_Id(2L, 10L)).thenReturn(false);

        assertThatThrownBy(() -> assignmentService.createAssignment(principal, request))
                .isInstanceOf(ForbiddenOperationException.class)
                .hasMessageContaining("not assigned to teach");

        verify(assignmentRepository, never()).save(any());
    }

    @Test
    void createAssignment_succeedsWhenTeacherIsAssigned() {
        UserPrincipal principal = new UserPrincipal(2L, "teacher@asms.com", "TEACHER");
        CreateAssignmentRequest request = createRequest();

        when(userRepository.findById(2L)).thenReturn(Optional.of(teacher));
        when(subjectRepository.findById(10L)).thenReturn(Optional.of(math));
        when(teacherSubjectAssignmentRepository.existsByTeacher_IdAndSubject_Id(2L, 10L)).thenReturn(true);
        when(assignmentRepository.save(any(Assignment.class))).thenAnswer(inv -> {
            Assignment a = inv.getArgument(0);
            a.setId(100L);
            return a;
        });

        ResponseEntity<APIResponse<AssignmentResponse>> result = assignmentService.createAssignment(principal, request);
        AssignmentResponse response = result.getBody().getData();

        assertThat(response.getId()).isEqualTo(100L);
        assertThat(response.getStatus()).isEqualTo("PUBLISHED");
        assertThat(response.getClassId()).isEqualTo(1L);
    }

    @Test
    void updateAssignment_forbidsNonOwningTeacher() {
        UserPrincipal otherTeacher = new UserPrincipal(99L, "other@asms.com", "TEACHER");
        Assignment assignment = Assignment.builder()
                .id(5L).teacher(teacher).subject(math).schoolClass(classA)
                .status(AssignmentStatus.DRAFT).maxMarks(BigDecimal.TEN).deadline(LocalDateTime.now().plusDays(1))
                .build();

        when(assignmentRepository.findById(5L)).thenReturn(Optional.of(assignment));

        assertThatThrownBy(() -> assignmentService.updateAssignment(otherTeacher, 5L, null))
                .isInstanceOf(ForbiddenOperationException.class)
                .hasMessageContaining("your own assignments");
    }

    @Test
    void listAssignments_studentOnlySeesPublishedAssignmentsForOwnClass() {
        UserPrincipal principal = new UserPrincipal(3L, "student@asms.com", "STUDENT");
        Assignment published = Assignment.builder()
                .id(1L).teacher(teacher).subject(math).schoolClass(classA)
                .status(AssignmentStatus.PUBLISHED).maxMarks(BigDecimal.TEN).deadline(LocalDateTime.now().plusDays(1))
                .build();

        when(userRepository.findById(3L)).thenReturn(Optional.of(student));
        when(assignmentRepository.findBySchoolClass_IdAndStatus(1L, AssignmentStatus.PUBLISHED))
                .thenReturn(List.of(published));

        List<AssignmentResponse> result = assignmentService.listAssignments(principal).getBody().getData();

        assertThat(result).hasSize(1);
        assertThat(result.get(0).getStatus()).isEqualTo("PUBLISHED");
        verify(assignmentRepository, never()).findByTeacher_Id(any());
    }

    @Test
    void getAssignment_forbidsStudentFromViewingDraftAssignment() {
        UserPrincipal principal = new UserPrincipal(3L, "student@asms.com", "STUDENT");
        Assignment draft = Assignment.builder()
                .id(1L).teacher(teacher).subject(math).schoolClass(classA)
                .status(AssignmentStatus.DRAFT).maxMarks(BigDecimal.TEN).deadline(LocalDateTime.now().plusDays(1))
                .build();

        when(assignmentRepository.findById(1L)).thenReturn(Optional.of(draft));
        when(userRepository.findById(3L)).thenReturn(Optional.of(student));

        assertThatThrownBy(() -> assignmentService.getAssignment(principal, 1L))
                .isInstanceOf(ForbiddenOperationException.class);
    }

    @Test
    void getAssignment_throwsNotFoundForMissingId() {
        when(assignmentRepository.findById(404L)).thenReturn(Optional.empty());
        UserPrincipal principal = new UserPrincipal(3L, "student@asms.com", "STUDENT");

        assertThatThrownBy(() -> assignmentService.getAssignment(principal, 404L))
                .isInstanceOf(ResourceNotFoundException.class);
    }
}
