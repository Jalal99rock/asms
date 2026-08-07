package com.onnorokom.asms.controller;

import com.onnorokom.asms.constant.APIRouteList;
import com.onnorokom.asms.dto.academic.ClassRequest;
import com.onnorokom.asms.dto.academic.ClassResponse;
import com.onnorokom.asms.helper.APIResponse;
import com.onnorokom.asms.service.ClassService;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping(APIRouteList.CLASS_BASE)
@RequiredArgsConstructor
@Tag(name = "Classes", description = "Admin-managed classes/courses")
public class ClassController {

    private final ClassService classService;

    @RequestMapping(value = APIRouteList.CLASS_SAVE, method = RequestMethod.POST)
    public ResponseEntity<APIResponse<ClassResponse>> create(@Valid @RequestBody ClassRequest request) {
        return classService.createClass(request);
    }

    @RequestMapping(value = APIRouteList.CLASS_LIST, method = RequestMethod.GET)
    public ResponseEntity<APIResponse<List<ClassResponse>>> list() {
        return classService.listClasses();
    }
}
