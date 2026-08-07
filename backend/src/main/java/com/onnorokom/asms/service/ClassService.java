package com.onnorokom.asms.service;

import com.onnorokom.asms.dto.academic.ClassRequest;
import com.onnorokom.asms.dto.academic.ClassResponse;
import com.onnorokom.asms.helper.APIResponse;
import org.springframework.http.ResponseEntity;

import java.util.List;

public interface ClassService {
    ResponseEntity<APIResponse<ClassResponse>> createClass(ClassRequest request);
    ResponseEntity<APIResponse<List<ClassResponse>>> listClasses();
}
