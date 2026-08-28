package com.oceanhazard.service;

import com.oceanhazard.dto.CategoryDto;
import com.oceanhazard.dto.HazardReportDto;
import com.oceanhazard.dto.UserDto;
import com.oceanhazard.entity.*;
import com.oceanhazard.exception.BadRequestException;
import com.oceanhazard.exception.ResourceNotFoundException;
import com.oceanhazard.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
public class HazardReportService {

    private final HazardReportRepository reportRepository;
    private final HazardCategoryRepository categoryRepository;
    private final ReportVerificationRepository verificationRepository;
    private final UserRepository userRepository;
    private final NotificationService notificationService;
    private final AuditLogService auditLogService;
    private final FileStorageService fileStorageService;
    private final AuthService authService;
    private final HazardCategoryService categoryService;

    @Transactional
    public HazardReportDto.ReportResponse createReport(HazardReportDto.CreateRequest request,
                                                        MultipartFile image, User currentUser) {
        HazardCategory category = categoryRepository.findById(request.getCategoryId())
                .orElseThrow(() -> new ResourceNotFoundException("Category not found"));

        HazardReport report = new HazardReport();
        report.setUser(currentUser);
        report.setCategory(category);
        report.setTitle(request.getTitle());
        report.setDescription(request.getDescription());
        report.setLatitude(request.getLatitude());
        report.setLongitude(request.getLongitude());
        report.setLocationName(request.getLocationName());
        report.setSeverity(request.getSeverity());
        report.setObservedAt(request.getObservedAt());
        report.setStatus(HazardReport.Status.PENDING);

        if (image != null && !image.isEmpty()) {
            report.setImageUrl(fileStorageService.storeFile(image));
        }

        HazardReport saved = reportRepository.save(report);
        auditLogService.log(currentUser, "REPORT_CREATED", "HazardReport", saved.getId(),
                "Report created: " + saved.getTitle());
        return mapToResponse(saved, currentUser);
    }

    public Page<HazardReportDto.ReportResponse> getReports(String status, String severity,
                                                            Long categoryId, String fromDate,
                                                            String toDate, String search,
                                                            Pageable pageable, User currentUser) {
        HazardReport.Status statusEnum = parseEnum(HazardReport.Status.class, status);
        HazardReport.Severity severityEnum = parseEnum(HazardReport.Severity.class, severity);
        LocalDateTime from = fromDate != null ? LocalDateTime.parse(fromDate) : null;
        LocalDateTime to = toDate != null ? LocalDateTime.parse(toDate) : null;

        return reportRepository.findWithFilters(statusEnum, severityEnum, categoryId, from, to, search, pageable)
                .map(r -> mapToResponse(r, currentUser));
    }

    public HazardReportDto.ReportResponse getReportById(Long id, User currentUser) {
        return mapToResponse(findById(id), currentUser);
    }

    public Page<HazardReportDto.ReportResponse> getMyReports(User currentUser, Pageable pageable) {
        return reportRepository.findByUser(currentUser, pageable)
                .map(r -> mapToResponse(r, currentUser));
    }

    @Transactional
    public HazardReportDto.ReportResponse updateReport(Long id, HazardReportDto.UpdateRequest request,
                                                        MultipartFile image, User currentUser) {
        HazardReport report = findById(id);
        if (!report.getUser().getId().equals(currentUser.getId())) {
            throw new AccessDeniedException("You can only edit your own reports.");
        }
        if (report.getStatus() != HazardReport.Status.PENDING) {
            throw new BadRequestException("Only pending reports can be edited.");
        }

        if (request.getCategoryId() != null) {
            report.setCategory(categoryRepository.findById(request.getCategoryId())
                    .orElseThrow(() -> new ResourceNotFoundException("Category not found")));
        }
        if (request.getTitle() != null) report.setTitle(request.getTitle());
        if (request.getDescription() != null) report.setDescription(request.getDescription());
        if (request.getLatitude() != null) report.setLatitude(request.getLatitude());
        if (request.getLongitude() != null) report.setLongitude(request.getLongitude());
        if (request.getLocationName() != null) report.setLocationName(request.getLocationName());
        if (request.getSeverity() != null) report.setSeverity(request.getSeverity());
        if (request.getObservedAt() != null) report.setObservedAt(request.getObservedAt());
        if (image != null && !image.isEmpty()) report.setImageUrl(fileStorageService.storeFile(image));

        return mapToResponse(reportRepository.save(report), currentUser);
    }

    @Transactional
    public void deleteReport(Long id, User currentUser) {
        HazardReport report = findById(id);
        boolean isOwner = report.getUser().getId().equals(currentUser.getId());
        boolean isAdmin = currentUser.getRole() == User.Role.ADMIN;
        if (!isOwner && !isAdmin) {
            throw new AccessDeniedException("You cannot delete this report.");
        }
        if (isOwner && report.getStatus() != HazardReport.Status.PENDING) {
            throw new BadRequestException("You can only delete pending reports.");
        }
        reportRepository.delete(report);
    }

    @Transactional
    public HazardReportDto.ReportResponse updateStatus(Long id, HazardReportDto.StatusUpdateRequest request,
                                                        User moderator) {
        HazardReport report = findById(id);
        HazardReport.Status oldStatus = report.getStatus();
        report.setStatus(request.getStatus());

        if (request.getStatus() == HazardReport.Status.VERIFIED) {
            report.setVerifiedAt(LocalDateTime.now());
            report.setVerifiedBy(moderator);
        }

        HazardReport saved = reportRepository.save(report);
        auditLogService.log(moderator, "REPORT_" + request.getStatus().name(), "HazardReport",
                id, "Status changed from " + oldStatus + " to " + request.getStatus());

        notificationService.createNotification(report.getUser(), report,
                "Report Status Updated",
                "Your report \"" + report.getTitle() + "\" status changed to " + request.getStatus().name());

        return mapToResponse(saved, moderator);
    }

    @Transactional
    public HazardReportDto.ReportResponse communityVerify(Long id, HazardReportDto.VerifyRequest request,
                                                           User currentUser) {
        HazardReport report = findById(id);
        if (report.getUser().getId().equals(currentUser.getId())) {
            throw new BadRequestException("You cannot verify your own report.");
        }
        if (verificationRepository.existsByReportIdAndUserId(id, currentUser.getId())) {
            throw new BadRequestException("You have already verified this report.");
        }

        ReportVerification verification = new ReportVerification();
        verification.setReport(report);
        verification.setUser(currentUser);
        verification.setVerified(request.isVerified());
        verification.setComment(request.getComment());
        verificationRepository.save(verification);

        notificationService.createNotification(report.getUser(), report,
                "Report Verified by Community",
                currentUser.getName() + " verified your report: \"" + report.getTitle() + "\"");

        return mapToResponse(report, currentUser);
    }

    private HazardReport findById(Long id) {
        return reportRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Report not found with id: " + id));
    }

    private <T extends Enum<T>> T parseEnum(Class<T> enumClass, String value) {
        if (value == null || value.isBlank()) return null;
        try { return Enum.valueOf(enumClass, value.toUpperCase()); }
        catch (Exception e) { return null; }
    }

    public HazardReportDto.ReportResponse mapToResponse(HazardReport r, User currentUser) {
        HazardReportDto.ReportResponse response = new HazardReportDto.ReportResponse();
        response.setId(r.getId());
        response.setUser(authService.mapToResponse(r.getUser()));
        response.setCategory(categoryService.mapToResponse(r.getCategory()));
        response.setTitle(r.getTitle());
        response.setDescription(r.getDescription());
        response.setLatitude(r.getLatitude());
        response.setLongitude(r.getLongitude());
        response.setLocationName(r.getLocationName());
        response.setSeverity(r.getSeverity());
        response.setObservedAt(r.getObservedAt());
        response.setStatus(r.getStatus());
        response.setImageUrl(r.getImageUrl());
        response.setCreatedAt(r.getCreatedAt());
        response.setUpdatedAt(r.getUpdatedAt());
        response.setVerifiedAt(r.getVerifiedAt());
        if (r.getVerifiedBy() != null) response.setVerifiedBy(authService.mapToResponse(r.getVerifiedBy()));
        response.setVerificationCount(verificationRepository.countByReportId(r.getId()));
        if (currentUser != null) {
            response.setVerifiedByCurrentUser(verificationRepository.existsByReportIdAndUserId(r.getId(), currentUser.getId()));
        }
        return response;
    }
}
