package com.oceanhazard.controller;

import com.oceanhazard.dto.ApiResponse;
import com.oceanhazard.dto.HazardReportDto;
import com.oceanhazard.entity.User;
import com.oceanhazard.service.HazardReportService;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/api/reports")
@RequiredArgsConstructor
@Tag(name = "Hazard Reports", description = "Report management endpoints")
public class HazardReportController {

    private final HazardReportService reportService;

    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<ApiResponse<HazardReportDto.ReportResponse>> createReport(
            @Valid @RequestPart("report") HazardReportDto.CreateRequest request,
            @RequestPart(value = "image", required = false) MultipartFile image,
            @AuthenticationPrincipal User user) {
        return ResponseEntity.ok(ApiResponse.success("Report submitted successfully", reportService.createReport(request, image, user)));
    }

    @GetMapping
    public ResponseEntity<ApiResponse<Page<HazardReportDto.ReportResponse>>> getReports(
            @RequestParam(required = false) String status,
            @RequestParam(required = false) String severity,
            @RequestParam(required = false) Long category,
            @RequestParam(required = false) String fromDate,
            @RequestParam(required = false) String toDate,
            @RequestParam(required = false) String search,
            Pageable pageable,
            @AuthenticationPrincipal User user) {
        return ResponseEntity.ok(ApiResponse.success(
                reportService.getReports(status, severity, category, fromDate, toDate, search, pageable, user)));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<HazardReportDto.ReportResponse>> getReport(
            @PathVariable Long id,
            @AuthenticationPrincipal User user) {
        return ResponseEntity.ok(ApiResponse.success(reportService.getReportById(id, user)));
    }

    @GetMapping("/my")
    public ResponseEntity<ApiResponse<Page<HazardReportDto.ReportResponse>>> getMyReports(
            @AuthenticationPrincipal User user, Pageable pageable) {
        return ResponseEntity.ok(ApiResponse.success(reportService.getMyReports(user, pageable)));
    }

    @PutMapping(value = "/{id}", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<ApiResponse<HazardReportDto.ReportResponse>> updateReport(
            @PathVariable Long id,
            @RequestPart("report") HazardReportDto.UpdateRequest request,
            @RequestPart(value = "image", required = false) MultipartFile image,
            @AuthenticationPrincipal User user) {
        return ResponseEntity.ok(ApiResponse.success("Report updated", reportService.updateReport(id, request, image, user)));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> deleteReport(
            @PathVariable Long id,
            @AuthenticationPrincipal User user) {
        reportService.deleteReport(id, user);
        return ResponseEntity.ok(ApiResponse.success("Report deleted", null));
    }

    @PostMapping("/{id}/verify")
    public ResponseEntity<ApiResponse<HazardReportDto.ReportResponse>> communityVerify(
            @PathVariable Long id,
            @RequestBody HazardReportDto.VerifyRequest request,
            @AuthenticationPrincipal User user) {
        return ResponseEntity.ok(ApiResponse.success("Verification submitted", reportService.communityVerify(id, request, user)));
    }

    @PatchMapping("/{id}/status")
    public ResponseEntity<ApiResponse<HazardReportDto.ReportResponse>> updateStatus(
            @PathVariable Long id,
            @RequestBody HazardReportDto.StatusUpdateRequest request,
            @AuthenticationPrincipal User user) {
        return ResponseEntity.ok(ApiResponse.success("Status updated", reportService.updateStatus(id, request, user)));
    }
}
