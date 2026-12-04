package jjcet.attendance.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import java.util.List;
import jjcet.attendance.dto.response.CoAdminScopeDto;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CreateUserRequest {
    @NotBlank(message = "Full name is required")
    @Size(max = 100)
    private String fullName;

    @NotBlank(message = "User ID is required")
    @Size(max = 100)
    private String userId;

    @Size(max = 100)
    private String email;

    @NotBlank(message = "Initial password is required")
    @Size(min = 6, max = 100)
    private String password;

    @NotBlank(message = "Role is required")
    private String role;

    private Boolean operatorModeEnabled;
    private List<String> permissions;
    private List<CoAdminScopeDto> adminScopes;
    private Long departmentId;

    @NotBlank(message = "Administrator password is required")
    private String adminPassword;
}
