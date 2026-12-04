package jjcet.attendance.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CoAdminScopeDto {
    private String scopeType;
    private Long departmentId;
    private Long batchId;
    private Long sectionId;
    private String label;
}
