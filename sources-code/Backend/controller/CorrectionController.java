package jjcet.attendance.controller;

import jakarta.validation.Valid;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import jjcet.attendance.dto.request.CorrectionRequestDto;
import jjcet.attendance.dto.response.ApiResponse;
import jjcet.attendance.entity.AttendanceCorrectionRequest;
import jjcet.attendance.service.CorrectionService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/corrections")
@RequiredArgsConstructor
@Slf4j
public class CorrectionController {

    private final CorrectionService correctionService;

    @PostMapping
    @PreAuthorize("hasAnyRole('USER', 'CO_ADMIN', 'ADMIN')")
    public ResponseEntity<ApiResponse<AttendanceCorrectionRequest>> createRequest(@Valid @RequestBody CorrectionRequestDto dto) {
        String username = SecurityContextHolder.getContext().getAuthentication().getName();
        AttendanceCorrectionRequest req = correctionService.createRequest(dto, username);
        return ResponseEntity.ok(ApiResponse.<AttendanceCorrectionRequest>builder()
                .success(true)
                .message("Correction request sent to the administrator.")
                .data(req)
                .timestamp(LocalDateTime.now())
                .build());
    }

    @GetMapping
    @PreAuthorize("hasAnyRole('USER', 'CO_ADMIN', 'ADMIN')")
    public ResponseEntity<ApiResponse<List<AttendanceCorrectionRequest>>> listRequests(@RequestParam(required = false) String status) {
        String username = SecurityContextHolder.getContext().getAuthentication().getName();
        List<AttendanceCorrectionRequest> list = correctionService.listRequests(status, username);
        return ResponseEntity.ok(ApiResponse.<List<AttendanceCorrectionRequest>>builder()
                .success(true)
                .message("Correction requests fetched")
                .data(list)
                .timestamp(LocalDateTime.now())
                .build());
    }

    @PostMapping("/{id}/approve")
    @PreAuthorize("hasRole('ADMIN') or hasAuthority('PERM_APPROVE_CORRECTIONS')")
    public ResponseEntity<ApiResponse<AttendanceCorrectionRequest>> approveRequest(@PathVariable Long id) {
        String adminUsername = SecurityContextHolder.getContext().getAuthentication().getName();
        AttendanceCorrectionRequest req = correctionService.approveRequest(id, adminUsername);
        return ResponseEntity.ok(ApiResponse.<AttendanceCorrectionRequest>builder()
                .success(true)
                .message("Correction approved and logged.")
                .data(req)
                .timestamp(LocalDateTime.now())
                .build());
    }

    @PostMapping("/{id}/reject")
    @PreAuthorize("hasRole('ADMIN') or hasAuthority('PERM_APPROVE_CORRECTIONS')")
    public ResponseEntity<ApiResponse<AttendanceCorrectionRequest>> rejectRequest(
            @PathVariable Long id,
            @RequestBody(required = false) Map<String, String> body) {
        String adminUsername = SecurityContextHolder.getContext().getAuthentication().getName();
        String reason = body != null ? body.get("reason") : "Rejected by administrator";
        AttendanceCorrectionRequest req = correctionService.rejectRequest(id, reason, adminUsername);
        return ResponseEntity.ok(ApiResponse.<AttendanceCorrectionRequest>builder()
                .success(true)
                .message("Correction rejected.")
                .data(req)
                .timestamp(LocalDateTime.now())
                .build());
    }

    @PostMapping("/direct")
    @PreAuthorize("hasRole('ADMIN') or hasAuthority('PERM_APPROVE_CORRECTIONS')")
    public ResponseEntity<ApiResponse<AttendanceCorrectionRequest>> directCorrection(@Valid @RequestBody CorrectionRequestDto dto) {
        String adminUsername = SecurityContextHolder.getContext().getAuthentication().getName();
        AttendanceCorrectionRequest req = correctionService.directCorrection(dto, adminUsername);
        return ResponseEntity.ok(ApiResponse.<AttendanceCorrectionRequest>builder()
                .success(true)
                .message("Correction approved and logged.")
                .data(req)
                .timestamp(LocalDateTime.now())
                .build());
    }
}
