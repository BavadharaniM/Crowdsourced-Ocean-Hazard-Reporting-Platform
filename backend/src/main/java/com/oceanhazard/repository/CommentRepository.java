package com.oceanhazard.repository;

import com.oceanhazard.entity.Comment;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CommentRepository extends JpaRepository<Comment, Long> {
    Page<Comment> findByReportIdOrderByCreatedAtDesc(Long reportId, Pageable pageable);
}
