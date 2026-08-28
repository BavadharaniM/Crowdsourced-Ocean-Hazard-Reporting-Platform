package com.oceanhazard.service;

import com.oceanhazard.entity.HazardReport;
import com.oceanhazard.entity.User;
import com.oceanhazard.repository.HazardReportRepository;
import com.oceanhazard.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class AnalyticsService {

    private final HazardReportRepository reportRepository;
    private final UserRepository userRepository;

    public Map<String, Object> getDashboardStats() {
        Map<String, Object> stats = new HashMap<>();
        stats.put("totalReports", reportRepository.count());
        stats.put("pendingReports", reportRepository.countByStatus(HazardReport.Status.PENDING));
        stats.put("verifiedReports", reportRepository.countByStatus(HazardReport.Status.VERIFIED));
        stats.put("rejectedReports", reportRepository.countByStatus(HazardReport.Status.REJECTED));
        stats.put("underReviewReports", reportRepository.countByStatus(HazardReport.Status.UNDER_REVIEW));
        stats.put("resolvedReports", reportRepository.countByStatus(HazardReport.Status.RESOLVED));
        stats.put("criticalHazards", reportRepository.countBySeverity(HazardReport.Severity.CRITICAL));
        stats.put("highHazards", reportRepository.countBySeverity(HazardReport.Severity.HIGH));
        stats.put("totalUsers", userRepository.count());
        stats.put("activeUsers", userRepository.countByIsActive(true));
        return stats;
    }

    public Map<String, Object> getAnalytics() {
        Map<String, Object> analytics = new HashMap<>();

        List<Object[]> byCategory = reportRepository.countByCategory();
        Map<String, Long> categoryMap = new HashMap<>();
        byCategory.forEach(row -> categoryMap.put((String) row[0], (Long) row[1]));
        analytics.put("byCategory", categoryMap);

        List<Object[]> bySeverity = reportRepository.countBySeverityGroup();
        Map<String, Long> severityMap = new HashMap<>();
        bySeverity.forEach(row -> severityMap.put(row[0].toString(), (Long) row[1]));
        analytics.put("bySeverity", severityMap);

        List<Object[]> byStatus = reportRepository.countByStatusGroup();
        Map<String, Long> statusMap = new HashMap<>();
        byStatus.forEach(row -> statusMap.put(row[0].toString(), (Long) row[1]));
        analytics.put("byStatus", statusMap);

        List<Object[]> overTime = reportRepository.countByDateSince(LocalDateTime.now().minusDays(30));
        analytics.put("overTime", overTime.stream().map(row -> Map.of("date", row[0].toString(), "count", row[1])).toList());

        return analytics;
    }
}
