package com.onnorokom.asms.controller;

import com.onnorokom.asms.constant.APIRouteList;
import com.onnorokom.asms.dto.academic.TeacherAssignmentRequest;
import com.onnorokom.asms.dto.academic.TeacherAssignmentResponse;
import com.onnorokom.asms.exception.domain.ForbiddenOperationException;
import com.onnorokom.asms.helper.APIResponse;
import com.onnorokom.asms.security.CurrentUserProvider;
import com.onnorokom.asms.security.UserPrincipal;
import com.onnorokom.asms.service.TeacherAssignmentService;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping(APIRouteList.TEACHER_ASSIGNMENT_BASE)
@RequiredArgsConstructor
@Tag(name = "Teacher Assignments", description = "Admin assigns teachers to subjects/classes; teachers can view their own")
public class TeacherAssignmentController {

    private final TeacherAssignmentService teacherAssignmentService;
    private final CurrentUserProvider currentUserProvider;

    @RequestMapping(value = APIRouteList.TEACHER_ASSIGNMENT_SAVE, method = RequestMethod.POST)
    public ResponseEntity<APIResponse<TeacherAssignmentResponse>> assign(@Valid @RequestBody TeacherAssignmentRequest request) {
        return teacherAssignmentService.assignTeacher(request);
    }

    /**
     * Admins may query any teacher's assignments via teacherId.
     * Teachers may only fetch their own list; the query param, if present, must match their own id.
     */
    @RequestMapping(value = APIRouteList.TEACHER_ASSIGNMENT_LIST, method = RequestMethod.GET)
    public ResponseEntity<APIResponse<List<TeacherAssignmentResponse>>> listForTeacher(
            @RequestParam(required = false) Long teacherId) {
        UserPrincipal principal = currentUserProvider.get();

        Long effectiveTeacherId = teacherId;
        if ("TEACHER".equals(principal.role())) {
            if (teacherId != null && !teacherId.equals(principal.id())) {
                throw new ForbiddenOperationException("Teachers may only view their own subject assignments");
            }
            effectiveTeacherId = principal.id();
        }

        return teacherAssignmentService.listAssignmentsForTeacher(effectiveTeacherId);
    }
}
