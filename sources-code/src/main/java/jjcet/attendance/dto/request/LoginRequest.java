package jjcet.attendance.dto.request;

import com.fasterxml.jackson.annotation.JsonAlias;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
public class LoginRequest {

    @NotBlank(message = "Identifier (User ID or Email) is required")
    @Size(max = 100)
    @JsonAlias({"username", "userId"})
    private String identifier;

    @Size(max = 100)
    private String password;
}
