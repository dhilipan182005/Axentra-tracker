package jjcet.attendance.dto.response;

import java.time.LocalDateTime;

public class ApiResponse<T> {
    private final boolean success;
    private final String message;
    private final T data;
    private final LocalDateTime timestamp;

    public ApiResponse(boolean success, String message, T data, LocalDateTime timestamp) {
        this.success = success;
        this.message = message;
        this.data = data;
        this.timestamp = timestamp != null ? timestamp : LocalDateTime.now();
    }

    public ApiResponse(boolean success, String message, T data) {
        this(success, message, data, LocalDateTime.now());
    }

    public ApiResponse(boolean success, String message) {
        this(success, message, null, LocalDateTime.now());
    }

    public static <T> ApiResponseBuilder<T> builder() {
        return new ApiResponseBuilder<T>();
    }

    public boolean isSuccess() {
        return this.success;
    }

    public String getMessage() {
        return this.message;
    }

    public T getData() {
        return this.data;
    }

    public LocalDateTime getTimestamp() {
        return this.timestamp;
    }

    public static class ApiResponseBuilder<T> {
        private boolean success;
        private String message;
        private Object data;
        private LocalDateTime timestamp = LocalDateTime.now();

        public ApiResponseBuilder<T> success(boolean success) {
            this.success = success;
            return this;
        }

        public ApiResponseBuilder<T> message(String message) {
            this.message = message;
            return this;
        }

        public <D> ApiResponseBuilder<D> data(D data) {
            this.data = data;
            @SuppressWarnings("unchecked")
            ApiResponseBuilder<D> self = (ApiResponseBuilder<D>) this;
            return self;
        }

        public ApiResponseBuilder<T> timestamp(LocalDateTime timestamp) {
            this.timestamp = timestamp;
            return this;
        }

        @SuppressWarnings("unchecked")
        public <R> ApiResponse<R> build() {
            return new ApiResponse<R>(this.success, this.message, (R) this.data, this.timestamp);
        }

        public String toString() {
            return "ApiResponse.ApiResponseBuilder(success=" + this.success + ", message=" + this.message + ", data=" + String.valueOf(this.data) + ", timestamp=" + String.valueOf(this.timestamp) + ")";
        }
    }
}
