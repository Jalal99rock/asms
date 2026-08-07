package com.onnorokom.asms.dto.academic;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class ClassRequest {
    @NotBlank @Size(max = 150)
    private String name;

    @Size(max = 500)
    private String description;
}
