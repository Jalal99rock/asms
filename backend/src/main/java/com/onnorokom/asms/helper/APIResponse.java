package com.onnorokom.asms.helper;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
public class APIResponse<T> {
    private boolean success;
    private int code;
    private String message;
    private T data;

    public static <T> APIResponse<T> of(boolean success, int code, String message, T data) {
        return new APIResponse<>(success, code, message, data);
    }
}
