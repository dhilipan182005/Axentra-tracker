/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  jakarta.validation.Valid
 *  jakarta.validation.constraints.Positive
 *  lombok.Generated
 *  org.slf4j.Logger
 *  org.slf4j.LoggerFactory
 *  org.springframework.http.HttpStatus
 *  org.springframework.http.HttpStatusCode
 *  org.springframework.http.ResponseEntity
 *  org.springframework.web.bind.annotation.GetMapping
 *  org.springframework.web.bind.annotation.PathVariable
 *  org.springframework.web.bind.annotation.PostMapping
 *  org.springframework.web.bind.annotation.RequestBody
 *  org.springframework.web.bind.annotation.RequestMapping
 *  org.springframework.web.bind.annotation.RestController
 */
package jjcet.attendance.controller;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Positive;
import java.time.LocalDateTime;
import jjcet.attendance.dto.request.AttendanceRequest;
import jjcet.attendance.dto.request.BarcodeAttendanceRequest;
import jjcet.attendance.dto.response.ApiResponse;
import jjcet.attendance.dto.response.AttendanceResponse;
import jjcet.attendance.dto.response.AttendanceSummary;
import jjcet.attendance.service.AttendanceService;
import lombok.Generated;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping(value={"/api/attendance"})
public class AttendanceController {
    @Generated
    private static final Logger log = LoggerFactory.getLogger(AttendanceController.class);
    private final AttendanceService attendanceService;

    @PostMapping
    public ResponseEntity<ApiResponse<AttendanceResponse>> markAttendance(@Valid @RequestBody AttendanceRequest request) {
        log.info("Marking manual attendance for student ID: {}", (Object)request.getStudentId());
        return this.buildCreatedResponse("Attendance marked successfully", this.attendanceService.markAttendanceWithTeacher(request));
    }

    @PostMapping(value={"/barcode"})
    public ResponseEntity<ApiResponse<AttendanceResponse>> markByBarcode(@Valid @RequestBody BarcodeAttendanceRequest request) {
        log.info("Marking barcode attendance for data: {}", (Object)request.getRegisterNumber());
        return this.buildCreatedResponse("Attendance marked via barcode", this.attendanceService.markAttendanceByBarcode(request));
    }

    @GetMapping(value={"/summary/{studentId}"})
    public ResponseEntity<ApiResponse<AttendanceSummary>> getSummary(@PathVariable @Positive Long studentId) {
        log.info("Fetching attendance summary for student ID: {}", (Object)studentId);
        return this.buildOkResponse("Attendance summary fetched", this.attendanceService.getAttendanceSummary(studentId));
    }

    private <T> ResponseEntity<ApiResponse<T>> buildCreatedResponse(String message, T data) {
        return ResponseEntity.status((HttpStatusCode)HttpStatus.CREATED).body(ApiResponse.builder().success(true).message(message).data(data).timestamp(LocalDateTime.now()).build());
    }

    private <T> ResponseEntity<ApiResponse<T>> buildOkResponse(String message, T data) {
        return ResponseEntity.ok(ApiResponse.builder().success(true).message(message).data(data).timestamp(LocalDateTime.now()).build());
    }

    @Generated
    public AttendanceController(AttendanceService attendanceService) {
        this.attendanceService = attendanceService;
    }
}
