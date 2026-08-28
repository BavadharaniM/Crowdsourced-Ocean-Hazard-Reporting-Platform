package com.oceanhazard.controller;

import com.oceanhazard.dto.ApiResponse;
import com.oceanhazard.dto.CommentDto;
import com.oceanhazard.entity.User;
import com.oceanhazard.service.CommentService;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
@Tag(name = "Comments", description = "Report comments")
public class CommentController {

    private final CommentService commentService;

    @GetMapping("/api/reports/{reportId}/comments")
    public ResponseEntity<ApiResponse<Page<CommentDto.CommentResponse>>> getComments(
            @PathVariable Long reportId, Pageable pageable) {
        return ResponseEntity.ok(ApiResponse.success(commentService.getComments(reportId, pageable)));
    }

    @PostMapping("/api/reports/{reportId}/comments")
    public ResponseEntity<ApiResponse<CommentDto.CommentResponse>> addComment(
            @PathVariable Long reportId,
            @Valid @RequestBody CommentDto.CreateRequest request,
            @AuthenticationPrincipal User user) {
        return ResponseEntity.ok(ApiResponse.success("Comment added", commentService.addComment(reportId, request, user)));
    }

    @PutMapping("/api/comments/{id}")
    public ResponseEntity<ApiResponse<CommentDto.CommentResponse>> updateComment(
            @PathVariable Long id,
            @Valid @RequestBody CommentDto.CreateRequest request,
            @AuthenticationPrincipal User user) {
        return ResponseEntity.ok(ApiResponse.success("Comment updated", commentService.updateComment(id, request, user)));
    }

    @DeleteMapping("/api/comments/{id}")
    public ResponseEntity<ApiResponse<Void>> deleteComment(
            @PathVariable Long id,
            @AuthenticationPrincipal User user) {
        commentService.deleteComment(id, user);
        return ResponseEntity.ok(ApiResponse.success("Comment deleted", null));
    }
}
