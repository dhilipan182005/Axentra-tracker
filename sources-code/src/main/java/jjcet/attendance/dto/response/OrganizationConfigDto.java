package jjcet.attendance.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class OrganizationConfigDto {
    private Long id;
    private String orgCode;
    private String orgName;
    private String orgType;
    private String unitLabel;
    private String cohortLabel;
    private String groupLabel;
    private String memberLabel;
    private String operatorLabel;
    private String adminRoleLabel;
    private String coAdminRoleLabel;
    private String userRoleLabel;
    private String idFormatPrefix;
}
