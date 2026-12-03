/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  lombok.Generated
 *  org.slf4j.Logger
 *  org.slf4j.LoggerFactory
 *  org.springframework.http.MediaType
 *  org.springframework.http.ResponseEntity
 *  org.springframework.http.ResponseEntity$BodyBuilder
 *  org.springframework.security.access.prepost.PreAuthorize
 *  org.springframework.web.bind.annotation.GetMapping
 *  org.springframework.web.bind.annotation.PostMapping
 *  org.springframework.web.bind.annotation.RequestMapping
 *  org.springframework.web.bind.annotation.RequestParam
 *  org.springframework.web.bind.annotation.RestController
 *  org.springframework.web.multipart.MultipartFile
 */
package jjcet.attendance.controller;

import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import jjcet.attendance.dto.response.ApiResponse;
import jjcet.attendance.dto.response.CsvImportSummary;
import jjcet.attendance.service.CsvImportService;
import lombok.Generated;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping(value={"/api/admin/students/csv"})
@PreAuthorize(value="hasRole('ADMIN')")
public class CsvImportController {
    @Generated
    private static final Logger log = LoggerFactory.getLogger(CsvImportController.class);
    private final CsvImportService csvImportService;

    @GetMapping(value={"/template"})
    public ResponseEntity<byte[]> downloadTemplate() {
        byte[] content = this.csvImportService.csvTemplate().getBytes(StandardCharsets.UTF_8);
        return ResponseEntity.ok()
                .header("Content-Disposition", "attachment; filename=\"jjcet_erp_student_import_template.csv\"")
                .contentType(MediaType.parseMediaType("text/csv"))
                .body(content);
    }

    @PostMapping(value={"/preview"})
    public ResponseEntity<ApiResponse<CsvImportSummary>> preview(@RequestParam(value="file") MultipartFile file) {
        CsvImportSummary summary = this.csvImportService.preview(file);
        return ResponseEntity.ok(ApiResponse.builder().success(true).message("Preview ready. Nothing has been saved yet.").data(summary).timestamp(LocalDateTime.now()).build());
    }

    @PostMapping(value={"/confirm"})
    public ResponseEntity<ApiResponse<CsvImportSummary>> confirm(@RequestParam(value="file") MultipartFile file) {
        CsvImportSummary summary = this.csvImportService.confirm(file);
        return ResponseEntity.ok(ApiResponse.builder().success(true).message("Students imported successfully.").data(summary).timestamp(LocalDateTime.now()).build());
    }

    @Generated
    public CsvImportController(CsvImportService csvImportService) {
        this.csvImportService = csvImportService;
    }
}
