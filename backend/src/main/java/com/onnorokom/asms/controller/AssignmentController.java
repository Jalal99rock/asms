package com.onnorokom.asms.controller;

import com.onnorokom.asms.constant.APIRouteList;
import com.onnorokom.asms.dto.assignment.AssignmentResponse;
import com.onnorokom.asms.dto.assignment.CreateAssignmentRequest;
import com.onnorokom.asms.dto.assignment.UpdateAssignmentRequest;
import com.onnorokom.asms.helper.APIResponse;
import com.onnorokom.asms.security.CurrentUserProvider;
import com.onnorokom.asms.service.AssignmentService;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping(APIRouteList.ASSIGNMENT_BASE)
@RequiredArgsConstructor
@Tag(name = "Assignments", description = "Assignment creation, management, and role-aware listing")
public class AssignmentController {

    private final AssignmentService assignmentService;
    private final CurrentUserProvider currentUserProvider;

    @RequestMapping(value = APIRouteList.ASSIGNMENT_SAVE, method = RequestMethod.POST)
    public ResponseEntity<APIResponse<AssignmentResponse>> create(@Valid @RequestBody CreateAssignmentRequest request) {
        return assignmentService.createAssignment(currentUserProvider.get(), request);
    }

    @RequestMapping(value = APIRouteList.ASSIGNMENT_UPDATE, method = RequestMethod.PUT)
    public ResponseEntity<APIResponse<AssignmentResponse>> update(@PathVariable Long id, @Valid @RequestBody UpdateAssignmentRequest request) {
        return assignmentService.updateAssignment(currentUserProvider.get(), id, request);
    }

    @RequestMapping(value = APIRouteList.ASSIGNMENT_DELETE, method = RequestMethod.DELETE)
    public ResponseEntity<APIResponse<String>> delete(@PathVariable Long id) {
        return assignmentService.deleteAssignment(currentUserProvider.get(), id);
    }

    @RequestMapping(value = APIRouteList.ASSIGNMENT_BY_ID, method = RequestMethod.GET)
    public ResponseEntity<APIResponse<AssignmentResponse>> get(@PathVariable Long id) {
        return assignmentService.getAssignment(currentUserProvider.get(), id);
    }

    @RequestMapping(value = APIRouteList.ASSIGNMENT_LIST, method = RequestMethod.GET)
    public ResponseEntity<APIResponse<List<AssignmentResponse>>> list() {
        return assignmentService.listAssignments(currentUserProvider.get());
    }
}
