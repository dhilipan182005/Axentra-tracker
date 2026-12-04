package jjcet.attendance.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
public class RegisterTeacherRequest {
    @NotBlank(message = "Full Name is required")
    @Size(max = 100)
    private String name;

    private String userId;
    private String email;

    @NotBlank(message = "Password is required")
    @Size(min = 6, message = "Password must be at least 6 characters")
    private String password;

    private String employeeId;

    @NotBlank(message = "Access Type is required")
    @Pattern(regexp = "^(ADMIN|CO_ADMIN|USER|TEACHER)$", message = "Access must be ADMIN, CO_ADMIN, USER, or TEACHER")
    private String accessType;

    private String gender;
    private Long departmentId;
    private String adminPassword;

    public String resolveEmail() {
        if (this.email != null && !this.email.isBlank()) {
            return this.email.trim();
        }
        if (this.userId != null && !this.userId.isBlank()) {
            return this.userId.trim();
        }
        return null;
    }
}
