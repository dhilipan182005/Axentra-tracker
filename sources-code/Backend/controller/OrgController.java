package jjcet.attendance.controller;

import java.time.LocalDateTime;
import jjcet.attendance.dto.response.ApiResponse;
import jjcet.attendance.dto.response.OrganizationConfigDto;
import jjcet.attendance.service.OrganizationService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/org")
@RequiredArgsConstructor
public class OrgController {

    private final OrganizationService organizationService;

    @GetMapping("/config")
    public ResponseEntity<ApiResponse<OrganizationConfigDto>> getOrgConfig() {
        return ResponseEntity.ok(ApiResponse.<OrganizationConfigDto>builder()
                .success(true)
                .message("Organization configuration fetched")
                .data(this.organizationService.getOrgConfig())
                .timestamp(LocalDateTime.now())
                .build());
    }
}
