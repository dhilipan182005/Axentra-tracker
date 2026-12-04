package jjcet.attendance.dto.response;

import java.util.List;
import jjcet.attendance.entity.Role;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AuthResponse {
    private boolean success;
    private String token;
    @Builder.Default
    private String tokenType = "Bearer";
    private Long userId;
    private Long teacherId;
    private String name;
    private String userIdStr;
    private Role role;
    private String roleDisplayName;
    private boolean operatorModeEnabled;
    private List<String> permissions;
    private long expiresIn;
}
