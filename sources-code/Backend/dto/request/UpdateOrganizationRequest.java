package jjcet.attendance.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class UpdateOrganizationRequest {
    @NotBlank(message = "Organization name is required")
    @Size(max = 150)
    private String orgName;

    @Size(max = 32)
    private String orgCode;

    @Size(max = 32)
    private String orgType;

    @Size(max = 50)
    private String unitLabel;

    @Size(max = 50)
    private String cohortLabel;

    @Size(max = 50)
    private String groupLabel;

    @Size(max = 50)
    private String memberLabel;

    @Size(max = 50)
    private String operatorLabel;

    @Size(max = 50)
    private String adminRoleLabel;

    @Size(max = 50)
    private String coAdminRoleLabel;

    @Size(max = 50)
    private String userRoleLabel;

    @Size(max = 20)
    private String idFormatPrefix;

    private String adminPassword;
}
