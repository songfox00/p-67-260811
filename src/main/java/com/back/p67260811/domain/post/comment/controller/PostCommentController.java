package com.back.p67260811.domain.post.comment.controller;

import com.back.p67260811.domain.post.comment.dto.PostCommentDto;
import com.back.p67260811.domain.post.comment.entity.PostComment;
import com.back.p67260811.domain.post.post.entity.Post;
import com.back.p67260811.domain.post.post.service.PostService;
import com.back.p67260811.global.dto.RsData;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.RequiredArgsConstructor;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/v1/posts/{postId}/comments")
@Tag(name = "ApiV1CommentController", description = "댓글 API")
public class PostCommentController {

    private final PostService postService;

    record CommentWriteForm(
        @NotBlank(message = "댓글 내용을 입력해주세요.")
        @Size(min = 2, max = 100, message = "댓글 내용은 2글자 이상 100글자 이하로 입력해주세요.")
        String content
    ){}

    @Operation(summary = "다건 조회")
    @GetMapping()
    public List<PostCommentDto> list(
            @PathVariable int postId
    ){
        Post post = postService.findById(postId).get();

        List<PostCommentDto> commentDtoList = post.getComments().stream()
                .map(PostCommentDto::new)
                .toList();

        return commentDtoList;
    }

    @Operation(summary = "단건 조회")
    @GetMapping("/{commentId}")
    public PostCommentDto item(
            @PathVariable int postId,
            @PathVariable int commentId
    ){
        Post post = postService.findById(postId).get();

        PostComment postComment = post.findCommentById(commentId);

        return new PostCommentDto(postComment);
    }


    @PostMapping()
    @Transactional
    @Operation(summary = "댓글 작성")
    public RsData<PostCommentDto> write(
            @PathVariable int postId,
            @Valid CommentWriteForm form
    ) {

        Post post = postService.findById(postId).get();
        PostComment postComment = postService.writeComment(post,form.content);

        //db 저장
        postService.flush();

        return new RsData<>(
                "200-1",
                "%d번 댓글이 성공적으로 등록되었습니다." .formatted(postComment.getId()),
                new PostCommentDto(postComment)
        );
    }

    @DeleteMapping("/{commentId}")
    @Operation(summary = "댓글 삭제")
    @Transactional
    public RsData<Void> delete(
            @PathVariable int postId,
            @PathVariable int commentId
    ) {

        Post post = postService.findById(postId).get();
        postService.deleteComment(post, commentId);

        return new RsData<>(
                "200-1",
                "%d번 댓글이 삭제되었습니다." .formatted(commentId)
        );

    }

    record CommentModifyForm (
        @NotBlank(message = "댓글 내용을 입력해주세요.")
        @Size(min = 2, max = 100, message = "댓글 내용은 2글자 이상 100글자 이하로 입력해주세요.")
        String content
    ){}

    @PatchMapping("/{commentId}")
    @Transactional
    @Operation(summary = "댓글 수정")
    public RsData<Void> modify(
            @PathVariable int postId,
            @PathVariable int commentId,
            @Valid CommentModifyForm form
    ) {

        Post post = postService.findById(postId).get();
        postService.modifyComment(post, commentId, form.content);

        return new RsData<>(
                "200-1",
                "%d번 댓글이 수정되었습니다." .formatted(commentId)
        );
    }
}