package jjcet.attendance.dto.response;

import java.util.List;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class TeacherDTO {
    private Long id;
    private Long userId;
    private String name;
    private String employeeId;
    private String email;
    private String gender;
    private long assignedSectionsCount;
    private String assignmentsTooltip;
    private String assignmentsDescription;
    private List<Long> resolvedSectionIds;
    private boolean eveningClassAccess;
    private boolean active;
    private boolean operatorModeEnabled;
    private String departmentName;
    private String createdAt;
    private String updatedAt;
    private String lastLogin;
    private String accessType;
}
