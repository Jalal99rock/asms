package com.onnorokom.asms.service;

import com.onnorokom.asms.dto.academic.SubjectRequest;
import com.onnorokom.asms.dto.academic.SubjectResponse;
import com.onnorokom.asms.helper.APIResponse;
import org.springframework.http.ResponseEntity;

import java.util.List;

public interface SubjectService {
    ResponseEntity<APIResponse<SubjectResponse>> createSubject(SubjectRequest request);
    ResponseEntity<APIResponse<List<SubjectResponse>>> listSubjects(Long classId);
}
