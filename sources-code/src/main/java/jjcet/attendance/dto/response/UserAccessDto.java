package jjcet.attendance.dto.response;

import java.util.List;
import java.util.Map;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class UserAccessDto {
    private Long id;
    private String userId;
    private String fullName;
    private String email;
    private boolean active;
    private String role;
    private String roleDisplayName;
    private boolean operatorModeEnabled;
    private Long teacherId;
    private String employeeId;
    private List<String> permissions;
    private List<CoAdminScopeDto> adminScopes;
    private Map<String, Object> teacherScopes;
}
