package com.onnorokom.asms.dto.academic;

import lombok.Data;

@Data
public class SubjectResponse {
    private Long id;
    private String name;
    private Long classId;
    private String className;
}
