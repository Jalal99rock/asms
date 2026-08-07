package com.onnorokom.asms.serviceImpl;

import com.onnorokom.asms.dto.submission.*;
import com.onnorokom.asms.entity.*;
import com.onnorokom.asms.exception.domain.BadRequestException;
import com.onnorokom.asms.exception.domain.DuplicateResourceException;
import com.onnorokom.asms.exception.domain.ForbiddenOperationException;
import com.onnorokom.asms.repository.AssignmentRepository;
import com.onnorokom.asms.repository.SubmissionRepository;
import com.onnorokom.asms.repository.UserRepository;
import com.onnorokom.asms.security.UserPrincipal;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class SubmissionServiceImplTest {

    @Mock private SubmissionRepository submissionRepository;
    @Mock private AssignmentRepository assignmentRepository;
    @Mock private UserRepository userRepository;

    @InjectMocks
    private SubmissionServiceImpl submissionService;

    private SchoolClass classA;
    private Subject math;
    private User teacher;
    private User student;
    private Assignment publishedAssignment;

    @BeforeEach
    void setUp() {
        classA = SchoolClass.builder().id(1L).name("Class 10 - A").build();
        math = Subject.builder().id(10L).name("Mathematics").schoolClass(classA).build();
        teacher = User.builder().id(2L).fullName("Jane Teacher").role(Role.TEACHER).build();
        student = User.builder().id(3L).fullName("John Student").role(Role.STUDENT).schoolClass(classA).build();
        publishedAssignment = Assignment.builder()
                .id(50L).teacher(teacher).subject(math).schoolClass(classA)
                .status(AssignmentStatus.PUBLISHED).maxMarks(BigDecimal.valueOf(100))
                .deadline(LocalDateTime.now().plusDays(2))
                .build();
    }

    private CreateSubmissionRequest submissionRequest(Long assignmentId, String content) {
        CreateSubmissionRequest request = new CreateSubmissionRequest();
        request.setAssignmentId(assignmentId);
        request.setContent(content);
        return request;
    }

    @Test
    void submit_marksLateWhenPastDeadline() {
        publishedAssignment.setDeadline(LocalDateTime.now().minusHours(1));
        UserPrincipal principal = new UserPrincipal(3L, "student@asms.com", "STUDENT");
        CreateSubmissionRequest request = submissionRequest(50L, "my answer");

        when(userRepository.findById(3L)).thenReturn(Optional.of(student));
        when(assignmentRepository.findById(50L)).thenReturn(Optional.of(publishedAssignment));
        when(submissionRepository.existsByAssignment_IdAndStudent_Id(50L, 3L)).thenReturn(false);
        when(submissionRepository.save(any(Submission.class))).thenAnswer(inv -> {
            Submission s = inv.getArgument(0);
            s.setId(1L);
            return s;
        });

        SubmissionResponse response = submissionService.submit(principal, request).getBody().getData();

        assertThat(response.getStatus()).isEqualTo("LATE");
    }

    @Test
    void submit_rejectsDuplicateSubmission() {
        UserPrincipal principal = new UserPrincipal(3L, "student@asms.com", "STUDENT");
        CreateSubmissionRequest request = submissionRequest(50L, "my answer");

        when(userRepository.findById(3L)).thenReturn(Optional.of(student));
        when(assignmentRepository.findById(50L)).thenReturn(Optional.of(publishedAssignment));
        when(submissionRepository.existsByAssignment_IdAndStudent_Id(50L, 3L)).thenReturn(true);

        assertThatThrownBy(() -> submissionService.submit(principal, request))
                .isInstanceOf(DuplicateResourceException.class);

        verify(submissionRepository, never()).save(any());
    }

    @Test
    void submit_rejectsWhenAssignmentNotPublished() {
        publishedAssignment.setStatus(AssignmentStatus.DRAFT);
        UserPrincipal principal = new UserPrincipal(3L, "student@asms.com", "STUDENT");
        CreateSubmissionRequest request = submissionRequest(50L, "my answer");

        when(userRepository.findById(3L)).thenReturn(Optional.of(student));
        when(assignmentRepository.findById(50L)).thenReturn(Optional.of(publishedAssignment));

        assertThatThrownBy(() -> submissionService.submit(principal, request))
                .isInstanceOf(ForbiddenOperationException.class)
                .hasMessageContaining("not published");
    }

    @Test
    void submit_rejectsStudentFromDifferentClass() {
        SchoolClass otherClass = SchoolClass.builder().id(99L).name("Class 9 - B").build();
        User otherStudent = User.builder().id(4L).fullName("Other Student").role(Role.STUDENT).schoolClass(otherClass).build();
        UserPrincipal principal = new UserPrincipal(4L, "other@asms.com", "STUDENT");
        CreateSubmissionRequest request = submissionRequest(50L, "my answer");

        when(userRepository.findById(4L)).thenReturn(Optional.of(otherStudent));
        when(assignmentRepository.findById(50L)).thenReturn(Optional.of(publishedAssignment));

        assertThatThrownBy(() -> submissionService.submit(principal, request))
                .isInstanceOf(ForbiddenOperationException.class)
                .hasMessageContaining("not assigned to your class");
    }

    @Test
    void updateAnswer_rejectsAfterDeadline() {
        publishedAssignment.setDeadline(LocalDateTime.now().minusMinutes(5));
        Submission submission = Submission.builder()
                .id(1L).assignment(publishedAssignment).student(student)
                .content("old answer").status(SubmissionStatus.LATE)
                .build();
        UserPrincipal principal = new UserPrincipal(3L, "student@asms.com", "STUDENT");

        when(submissionRepository.findById(1L)).thenReturn(Optional.of(submission));

        UpdateSubmissionAnswerRequest request = new UpdateSubmissionAnswerRequest();
        request.setContent("new answer");

        assertThatThrownBy(() -> submissionService.updateAnswer(principal, 1L, request))
                .isInstanceOf(ForbiddenOperationException.class)
                .hasMessageContaining("deadline has passed");
    }

    @Test
    void updateAnswer_rejectsWhenAlreadyGraded() {
        Submission submission = Submission.builder()
                .id(1L).assignment(publishedAssignment).student(student)
                .content("old answer").status(SubmissionStatus.GRADED)
                .build();
        UserPrincipal principal = new UserPrincipal(3L, "student@asms.com", "STUDENT");

        when(submissionRepository.findById(1L)).thenReturn(Optional.of(submission));

        UpdateSubmissionAnswerRequest request = new UpdateSubmissionAnswerRequest();
        request.setContent("new answer");

        assertThatThrownBy(() -> submissionService.updateAnswer(principal, 1L, request))
                .isInstanceOf(ForbiddenOperationException.class)
                .hasMessageContaining("no longer be updated");
    }

    @Test
    void updateAnswer_rejectsNonOwningStudent() {
        Submission submission = Submission.builder()
                .id(1L).assignment(publishedAssignment).student(student)
                .content("old answer").status(SubmissionStatus.SUBMITTED)
                .build();
        UserPrincipal otherStudent = new UserPrincipal(4L, "other@asms.com", "STUDENT");

        when(submissionRepository.findById(1L)).thenReturn(Optional.of(submission));

        UpdateSubmissionAnswerRequest request = new UpdateSubmissionAnswerRequest();
        request.setContent("new answer");

        assertThatThrownBy(() -> submissionService.updateAnswer(otherStudent, 1L, request))
                .isInstanceOf(ForbiddenOperationException.class)
                .hasMessageContaining("your own submission");
    }

    @Test
    void grade_rejectsMarksAboveMax() {
        Submission submission = Submission.builder()
                .id(1L).assignment(publishedAssignment).student(student)
                .content("answer").status(SubmissionStatus.SUBMITTED)
                .build();
        UserPrincipal principal = new UserPrincipal(2L, "teacher@asms.com", "TEACHER");

        when(submissionRepository.findById(1L)).thenReturn(Optional.of(submission));

        GradeSubmissionRequest request = new GradeSubmissionRequest();
        request.setMarksObtained(BigDecimal.valueOf(150));
        request.setFeedback("Great job");

        assertThatThrownBy(() -> submissionService.grade(principal, 1L, request))
                .isInstanceOf(BadRequestException.class)
                .hasMessageContaining("cannot exceed");
    }

    @Test
    void grade_succeedsAndMarksSubmissionAsGraded() {
        Submission submission = Submission.builder()
                .id(1L).assignment(publishedAssignment).student(student)
                .content("answer").status(SubmissionStatus.SUBMITTED)
                .build();
        UserPrincipal principal = new UserPrincipal(2L, "teacher@asms.com", "TEACHER");

        when(submissionRepository.findById(1L)).thenReturn(Optional.of(submission));
        when(submissionRepository.save(any(Submission.class))).thenAnswer(inv -> inv.getArgument(0));

        GradeSubmissionRequest request = new GradeSubmissionRequest();
        request.setMarksObtained(BigDecimal.valueOf(90));
        request.setFeedback("Great job");

        SubmissionResponse response = submissionService.grade(principal, 1L, request).getBody().getData();

        assertThat(response.getStatus()).isEqualTo("GRADED");
        assertThat(response.getMarksObtained()).isEqualByComparingTo("90");
    }

    @Test
    void grade_rejectsTeacherGradingSomeoneElsesAssignment() {
        Submission submission = Submission.builder()
                .id(1L).assignment(publishedAssignment).student(student)
                .content("answer").status(SubmissionStatus.SUBMITTED)
                .build();
        UserPrincipal otherTeacher = new UserPrincipal(99L, "other-teacher@asms.com", "TEACHER");

        when(submissionRepository.findById(1L)).thenReturn(Optional.of(submission));

        GradeSubmissionRequest request = new GradeSubmissionRequest();
        request.setMarksObtained(BigDecimal.valueOf(50));
        request.setFeedback("ok");

        assertThatThrownBy(() -> submissionService.grade(otherTeacher, 1L, request))
                .isInstanceOf(ForbiddenOperationException.class)
                .hasMessageContaining("your own assignments");
    }
}
