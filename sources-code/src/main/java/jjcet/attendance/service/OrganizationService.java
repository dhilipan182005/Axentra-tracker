package jjcet.attendance.service;

import jjcet.attendance.dto.request.UpdateOrganizationRequest;
import jjcet.attendance.dto.response.OrganizationConfigDto;
import jjcet.attendance.entity.Organization;
import jjcet.attendance.entity.Role;
import jjcet.attendance.entity.SystemSetting;
import jjcet.attendance.entity.User;
import jjcet.attendance.exception.CustomException;
import jjcet.attendance.repository.OrganizationRepository;
import jjcet.attendance.repository.SystemSettingRepository;
import jjcet.attendance.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class OrganizationService {

    private final OrganizationRepository organizationRepository;
    private final SystemSettingRepository systemSettingRepository;
    private final AuditService auditService;

    @Autowired(required = false)
    private UserRepository userRepository;
    @Autowired(required = false)
    private PasswordEncoder passwordEncoder;

    @Transactional
    public Organization getActiveOrganization() {
        return this.organizationRepository.findFirstByActiveTrueOrderByIdAsc()
                .orElseGet(() -> {
                    Organization def = Organization.builder()
                            .orgCode("AXW01")
                            .orgName("Axentra Workspace")
                            .orgType("ORGANIZATION")
                            .unitLabel("Department")
                            .cohortLabel("Batch")
                            .groupLabel("Section")
                            .memberLabel("Member")
                            .operatorLabel("User")
                            .adminRoleLabel("Admin")
                            .coAdminRoleLabel("Co-Admin")
                            .userRoleLabel("User")
                            .idFormatPrefix("AXN")
                            .active(true)
                            .build();
                    return this.organizationRepository.save(def);
                });
    }

    @Transactional
    public OrganizationConfigDto getOrgConfig() {
        return toDto(getActiveOrganization());
    }

    @Transactional
    public OrganizationConfigDto updateOrganization(UpdateOrganizationRequest req) {
        if (this.userRepository != null && this.passwordEncoder != null) {
            Authentication auth = SecurityContextHolder.getContext().getAuthentication();
            String actorName = auth != null ? auth.getName() : null;
            User actor = actorName != null ? this.userRepository.findByUserIdIgnoreCase(actorName).orElse(null) : null;
            if (actor == null || actor.getRole() != Role.ADMIN
                    || req.getAdminPassword() == null || req.getAdminPassword().isBlank()
                    || !this.passwordEncoder.matches(req.getAdminPassword(), actor.getPassword())) {
                throw new CustomException("Valid administrator password is required to modify organization or role configuration", HttpStatus.FORBIDDEN);
            }
        }
        Organization org = getActiveOrganization();
        if (req.getOrgName() != null && !req.getOrgName().isBlank()) {
            org.setOrgName(req.getOrgName().trim());
        }
        if (req.getOrgCode() != null && !req.getOrgCode().isBlank()) {
            org.setOrgCode(req.getOrgCode().trim().toUpperCase());
        }
        if (req.getOrgType() != null && !req.getOrgType().isBlank()) {
            org.setOrgType(req.getOrgType().trim().toUpperCase());
        }
        if (req.getUnitLabel() != null && !req.getUnitLabel().isBlank()) {
            org.setUnitLabel(req.getUnitLabel().trim());
        }
        if (req.getCohortLabel() != null && !req.getCohortLabel().isBlank()) {
            org.setCohortLabel(req.getCohortLabel().trim());
        }
        if (req.getGroupLabel() != null && !req.getGroupLabel().isBlank()) {
            org.setGroupLabel(req.getGroupLabel().trim());
        }
        if (req.getMemberLabel() != null && !req.getMemberLabel().isBlank()) {
            org.setMemberLabel(req.getMemberLabel().trim());
        }
        if (req.getOperatorLabel() != null && !req.getOperatorLabel().isBlank()) {
            org.setOperatorLabel(req.getOperatorLabel().trim());
        }
        if (req.getAdminRoleLabel() != null && !req.getAdminRoleLabel().isBlank()) {
            org.setAdminRoleLabel(req.getAdminRoleLabel().trim());
        }
        if (req.getCoAdminRoleLabel() != null && !req.getCoAdminRoleLabel().isBlank()) {
            org.setCoAdminRoleLabel(req.getCoAdminRoleLabel().trim());
        }
        if (req.getUserRoleLabel() != null && !req.getUserRoleLabel().isBlank()) {
            org.setUserRoleLabel(req.getUserRoleLabel().trim());
        }
        if (req.getIdFormatPrefix() != null && !req.getIdFormatPrefix().isBlank()) {
            org.setIdFormatPrefix(req.getIdFormatPrefix().trim().toUpperCase());
        }
        Organization saved = this.organizationRepository.save(org);

        SystemSetting nameSetting = this.systemSettingRepository.findBySettingKey("COLLEGE_NAME")
                .orElseGet(() -> SystemSetting.builder().settingKey("COLLEGE_NAME").build());
        nameSetting.setSettingValue(saved.getOrgName());
        this.systemSettingRepository.save(nameSetting);

        this.auditService.logAction("Organization configuration updated: " + saved.getOrgName() + " (" + saved.getOrgCode() + ")");
        return toDto(saved);
    }

    public String resolveRoleDisplayName(Role role) {
        return getActiveOrganization().getRoleDisplayName(role);
    }

    public OrganizationConfigDto toDto(Organization org) {
        return OrganizationConfigDto.builder()
                .id(org.getId())
                .orgCode(org.getOrgCode())
                .orgName(org.getOrgName())
                .orgType(org.getOrgType())
                .unitLabel(org.getUnitLabel())
                .cohortLabel(org.getCohortLabel())
                .groupLabel(org.getGroupLabel())
                .memberLabel(org.getMemberLabel())
                .operatorLabel(org.getOperatorLabel())
                .adminRoleLabel(org.getAdminRoleLabel())
                .coAdminRoleLabel(org.getCoAdminRoleLabel())
                .userRoleLabel(org.getUserRoleLabel())
                .idFormatPrefix(org.getIdFormatPrefix())
                .build();
    }
}
