package com.farmMart.SecXT_v20.Dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ApiResponse<T> {

    private Boolean success;
    private String message;
    private T data;
    private String timeStamp;

    public ApiResponse(Boolean success, String message) {
        this.success = success;
        this.message = message;
        this.timeStamp = Instant.now().toString();
    }

    public ApiResponse(Boolean success, String message, T data) {
        this.success = success;
        this.message = message;
        this.data = data;
        this.timeStamp = Instant.now().toString();
    }
}
