package com.example.aircoachapp.model;

import com.google.gson.annotations.SerializedName;

import java.util.List;

/**
 * Spring Boot GlobalExceptionHandler 표준 에러 응답 DTO.
 */
public class ErrorResponse {

    @SerializedName("timestamp")
    public String timestamp;

    @SerializedName("status")
    public int status;

    @SerializedName("error")
    public String error;

    @SerializedName("code")
    public String code;

    @SerializedName("message")
    public String message;

    @SerializedName("path")
    public String path;

    @SerializedName("fieldErrors")
    public List<FieldError> fieldErrors;

    public static class FieldError {
        @SerializedName("field")
        public String field;

        @SerializedName("message")
        public String message;
    }
}
