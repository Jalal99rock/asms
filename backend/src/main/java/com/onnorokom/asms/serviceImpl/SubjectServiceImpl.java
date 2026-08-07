package com.onnorokom.asms.serviceImpl;

import com.onnorokom.asms.dto.academic.SubjectRequest;
import com.onnorokom.asms.dto.academic.SubjectResponse;
import com.onnorokom.asms.entity.SchoolClass;
import com.onnorokom.asms.entity.Subject;
import com.onnorokom.asms.exception.domain.ResourceNotFoundException;
import com.onnorokom.asms.helper.APIResponse;
import com.onnorokom.asms.repository.SchoolClassRepository;
import com.onnorokom.asms.repository.SubjectRepository;
import com.onnorokom.asms.service.SubjectService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.modelmapper.ModelMapper;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Slf4j
@RequiredArgsConstructor
public class SubjectServiceImpl implements SubjectService {

    private final SubjectRepository subjectRepository;
    private final SchoolClassRepository schoolClassRepository;
    private final ModelMapper modelMapper;

    @Override
    @Transactional
    public ResponseEntity<APIResponse<SubjectResponse>> createSubject(SubjectRequest request) {
        SchoolClass schoolClass = schoolClassRepository.findById(request.getClassId())
                .orElseThrow(() -> new ResourceNotFoundException("Class not found: " + request.getClassId()));

        Subject subject = Subject.builder()
                .name(request.getName())
                .schoolClass(schoolClass)
                .build();
        subject = subjectRepository.save(subject);
        log.info("Created subject id={} name={} classId={}", subject.getId(), subject.getName(), schoolClass.getId());

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(APIResponse.of(true, HttpStatus.CREATED.value(), "Subject created successfully", toResponse(subject)));
    }

    @Override
    @Transactional
    public ResponseEntity<APIResponse<List<SubjectResponse>>> listSubjects(Long classId) {
        List<Subject> subjects = classId != null
                ? subjectRepository.findBySchoolClass_Id(classId)
                : subjectRepository.findAll();
        List<SubjectResponse> response = subjects.stream().map(this::toResponse).toList();
        return ResponseEntity.ok(APIResponse.of(true, HttpStatus.OK.value(), "Subjects fetched successfully", response));
    }

    private SubjectResponse toResponse(Subject subject) {
        SubjectResponse response = new SubjectResponse();
        response.setId(subject.getId());
        response.setName(subject.getName());
        response.setClassId(subject.getSchoolClass().getId());
        response.setClassName(subject.getSchoolClass().getName());
        return response;
    }
}
