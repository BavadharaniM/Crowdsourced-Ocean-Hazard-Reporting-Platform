package com.oceanhazard.repository;

import com.oceanhazard.entity.ReportVerification;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface ReportVerificationRepository extends JpaRepository<ReportVerification, Long> {
    boolean existsByReportIdAndUserId(Long reportId, Long userId);
    long countByReportId(Long reportId);
    Optional<ReportVerification> findByReportIdAndUserId(Long reportId, Long userId);
}
