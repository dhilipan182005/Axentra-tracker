package jjcet.attendance.dto.request;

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
public class UpdateUserRoleRequest {
    private String role;
    private Boolean active;
    private Boolean operatorModeEnabled;
    private List<String> permissions;
    private List<CoAdminScopeDto> adminScopes;
    private TeacherScopePayload teacherScopes;
    private String adminPassword;

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class TeacherScopePayload {
        private List<Long> sectionIds;
        private List<Long> batchIds;
        private List<Long> departmentIds;
    }
}
