package com.onnorokom.asms.controller;

import com.onnorokom.asms.constant.APIRouteList;
import com.onnorokom.asms.dto.academic.SubjectRequest;
import com.onnorokom.asms.dto.academic.SubjectResponse;
import com.onnorokom.asms.helper.APIResponse;
import com.onnorokom.asms.service.SubjectService;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping(APIRouteList.SUBJECT_BASE)
@RequiredArgsConstructor
@Tag(name = "Subjects", description = "Admin-managed subjects")
public class SubjectController {

    private final SubjectService subjectService;

    @RequestMapping(value = APIRouteList.SUBJECT_SAVE, method = RequestMethod.POST)
    public ResponseEntity<APIResponse<SubjectResponse>> create(@Valid @RequestBody SubjectRequest request) {
        return subjectService.createSubject(request);
    }

    @RequestMapping(value = APIRouteList.SUBJECT_LIST, method = RequestMethod.GET)
    public ResponseEntity<APIResponse<List<SubjectResponse>>> list(@RequestParam(required = false) Long classId) {
        return subjectService.listSubjects(classId);
    }
}
