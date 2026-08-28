package com.oceanhazard.service;

import com.oceanhazard.dto.CommentDto;
import com.oceanhazard.entity.Comment;
import com.oceanhazard.entity.HazardReport;
import com.oceanhazard.entity.User;
import com.oceanhazard.exception.ResourceNotFoundException;
import com.oceanhazard.repository.CommentRepository;
import com.oceanhazard.repository.HazardReportRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class CommentService {

    private final CommentRepository commentRepository;
    private final HazardReportRepository reportRepository;
    private final AuthService authService;

    public Page<CommentDto.CommentResponse> getComments(Long reportId, Pageable pageable) {
        return commentRepository.findByReportIdOrderByCreatedAtDesc(reportId, pageable)
                .map(this::mapToResponse);
    }

    @Transactional
    public CommentDto.CommentResponse addComment(Long reportId, CommentDto.CreateRequest request, User user) {
        HazardReport report = reportRepository.findById(reportId)
                .orElseThrow(() -> new ResourceNotFoundException("Report not found"));
        Comment comment = new Comment();
        comment.setReport(report);
        comment.setUser(user);
        comment.setComment(request.getComment());
        return mapToResponse(commentRepository.save(comment));
    }

    @Transactional
    public CommentDto.CommentResponse updateComment(Long id, CommentDto.CreateRequest request, User user) {
        Comment comment = findById(id);
        if (!comment.getUser().getId().equals(user.getId())) {
            throw new AccessDeniedException("You can only edit your own comments.");
        }
        comment.setComment(request.getComment());
        return mapToResponse(commentRepository.save(comment));
    }

    @Transactional
    public void deleteComment(Long id, User user) {
        Comment comment = findById(id);
        boolean isOwner = comment.getUser().getId().equals(user.getId());
        boolean isAdmin = user.getRole() == User.Role.ADMIN || user.getRole() == User.Role.MODERATOR;
        if (!isOwner && !isAdmin) throw new AccessDeniedException("You cannot delete this comment.");
        commentRepository.delete(comment);
    }

    private Comment findById(Long id) {
        return commentRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Comment not found"));
    }

    private CommentDto.CommentResponse mapToResponse(Comment c) {
        CommentDto.CommentResponse response = new CommentDto.CommentResponse();
        response.setId(c.getId());
        response.setReportId(c.getReport().getId());
        response.setUser(authService.mapToResponse(c.getUser()));
        response.setComment(c.getComment());
        response.setCreatedAt(c.getCreatedAt());
        response.setUpdatedAt(c.getUpdatedAt());
        return response;
    }
}
