package com.oceanhazard.repository;

import com.oceanhazard.entity.HazardReport;
import com.oceanhazard.entity.User;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.List;

public interface HazardReportRepository extends JpaRepository<HazardReport, Long> {

    Page<HazardReport> findByUser(User user, Pageable pageable);

    @Query("SELECT r FROM HazardReport r WHERE " +
           "(:status IS NULL OR r.status = :status) AND " +
           "(:severity IS NULL OR r.severity = :severity) AND " +
           "(:categoryId IS NULL OR r.category.id = :categoryId) AND " +
           "(:fromDate IS NULL OR r.createdAt >= :fromDate) AND " +
           "(:toDate IS NULL OR r.createdAt <= :toDate) AND " +
           "(:search IS NULL OR LOWER(r.title) LIKE LOWER(CONCAT('%', :search, '%')) OR " +
           " LOWER(r.description) LIKE LOWER(CONCAT('%', :search, '%')) OR " +
           " LOWER(r.locationName) LIKE LOWER(CONCAT('%', :search, '%')))")
    Page<HazardReport> findWithFilters(
            @Param("status") HazardReport.Status status,
            @Param("severity") HazardReport.Severity severity,
            @Param("categoryId") Long categoryId,
            @Param("fromDate") LocalDateTime fromDate,
            @Param("toDate") LocalDateTime toDate,
            @Param("search") String search,
            Pageable pageable);

    List<HazardReport> findByStatusIn(List<HazardReport.Status> statuses);

    long countByStatus(HazardReport.Status status);
    long countBySeverity(HazardReport.Severity severity);

    @Query("SELECT r.category.name, COUNT(r) FROM HazardReport r GROUP BY r.category.name")
    List<Object[]> countByCategory();

    @Query("SELECT r.severity, COUNT(r) FROM HazardReport r GROUP BY r.severity")
    List<Object[]> countBySeverityGroup();

    @Query("SELECT r.status, COUNT(r) FROM HazardReport r GROUP BY r.status")
    List<Object[]> countByStatusGroup();

    @Query("SELECT DATE(r.createdAt), COUNT(r) FROM HazardReport r WHERE r.createdAt >= :fromDate GROUP BY DATE(r.createdAt) ORDER BY DATE(r.createdAt)")
    List<Object[]> countByDateSince(@Param("fromDate") LocalDateTime fromDate);
}
