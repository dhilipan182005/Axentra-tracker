/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  lombok.Generated
 */
package jjcet.attendance.dto.response;

import java.time.LocalDateTime;
import java.util.Map;
import lombok.Generated;

public class ErrorResponse {
    private final String timestamp;
    private final int status;
    private final String error;
    private final String code;
    private final String message;
    private final String path;
    private final Map<String, String> validationErrors;
    private final String correlationId;

    @Generated
    private static String $default$timestamp() {
        return LocalDateTime.now().toString();
    }

    @Generated
    ErrorResponse(String timestamp, int status, String error, String code, String message, String path, Map<String, String> validationErrors, String correlationId) {
        this.timestamp = timestamp;
        this.status = status;
        this.error = error;
        this.code = code;
        this.message = message;
        this.path = path;
        this.validationErrors = validationErrors;
        this.correlationId = correlationId;
    }

    @Generated
    public static ErrorResponseBuilder builder() {
        return new ErrorResponseBuilder();
    }

    @Generated
    public String getTimestamp() {
        return this.timestamp;
    }

    @Generated
    public int getStatus() {
        return this.status;
    }

    @Generated
    public String getError() {
        return this.error;
    }

    @Generated
    public String getCode() {
        return this.code;
    }

    @Generated
    public String getMessage() {
        return this.message;
    }

    @Generated
    public String getPath() {
        return this.path;
    }

    @Generated
    public Map<String, String> getValidationErrors() {
        return this.validationErrors;
    }

    @Generated
    public String getCorrelationId() {
        return this.correlationId;
    }

    @Generated
    public static class ErrorResponseBuilder {
        @Generated
        private boolean timestamp$set;
        @Generated
        private String timestamp$value;
        @Generated
        private int status;
        @Generated
        private String error;
        @Generated
        private String code;
        @Generated
        private String message;
        @Generated
        private String path;
        @Generated
        private Map<String, String> validationErrors;
        @Generated
        private String correlationId;

        @Generated
        ErrorResponseBuilder() {
        }

        @Generated
        public ErrorResponseBuilder timestamp(String timestamp) {
            this.timestamp$value = timestamp;
            this.timestamp$set = true;
            return this;
        }

        @Generated
        public ErrorResponseBuilder status(int status) {
            this.status = status;
            return this;
        }

        @Generated
        public ErrorResponseBuilder error(String error) {
            this.error = error;
            return this;
        }

        @Generated
        public ErrorResponseBuilder code(String code) {
            this.code = code;
            return this;
        }

        @Generated
        public ErrorResponseBuilder message(String message) {
            this.message = message;
            return this;
        }

        @Generated
        public ErrorResponseBuilder path(String path) {
            this.path = path;
            return this;
        }

        @Generated
        public ErrorResponseBuilder validationErrors(Map<String, String> validationErrors) {
            this.validationErrors = validationErrors;
            return this;
        }

        @Generated
        public ErrorResponseBuilder correlationId(String correlationId) {
            this.correlationId = correlationId;
            return this;
        }

        @Generated
        public ErrorResponse build() {
            String timestamp$value = this.timestamp$value;
            if (!this.timestamp$set) {
                timestamp$value = ErrorResponse.$default$timestamp();
            }
            return new ErrorResponse(timestamp$value, this.status, this.error, this.code, this.message, this.path, this.validationErrors, this.correlationId);
        }

        @Generated
        public String toString() {
            return "ErrorResponse.ErrorResponseBuilder(timestamp$value=" + this.timestamp$value + ", status=" + this.status + ", error=" + this.error + ", code=" + this.code + ", message=" + this.message + ", path=" + this.path + ", validationErrors=" + String.valueOf(this.validationErrors) + ", correlationId=" + this.correlationId + ")";
        }
    }
}
