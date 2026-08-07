package com.onnorokom.asms.serviceImpl;

import com.onnorokom.asms.dto.academic.ClassRequest;
import com.onnorokom.asms.dto.academic.ClassResponse;
import com.onnorokom.asms.entity.SchoolClass;
import com.onnorokom.asms.helper.APIResponse;
import com.onnorokom.asms.repository.SchoolClassRepository;
import com.onnorokom.asms.service.ClassService;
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
public class ClassServiceImpl implements ClassService {

    private final SchoolClassRepository schoolClassRepository;
    private final ModelMapper modelMapper;

    @Override
    @Transactional
    public ResponseEntity<APIResponse<ClassResponse>> createClass(ClassRequest request) {
        SchoolClass schoolClass = SchoolClass.builder()
                .name(request.getName())
                .description(request.getDescription())
                .build();
        schoolClass = schoolClassRepository.save(schoolClass);
        log.info("Created class id={} name={}", schoolClass.getId(), schoolClass.getName());

        ClassResponse response = modelMapper.map(schoolClass, ClassResponse.class);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(APIResponse.of(true, HttpStatus.CREATED.value(), "Class created successfully", response));
    }

    @Override
    @Transactional
    public ResponseEntity<APIResponse<List<ClassResponse>>> listClasses() {
        List<ClassResponse> response = schoolClassRepository.findAll().stream()
                .map(c -> modelMapper.map(c, ClassResponse.class))
                .toList();
        return ResponseEntity.ok(APIResponse.of(true, HttpStatus.OK.value(), "Classes fetched successfully", response));
    }
}
