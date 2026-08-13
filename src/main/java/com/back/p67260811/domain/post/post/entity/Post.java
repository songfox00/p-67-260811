package com.back.p67260811.domain.post.post.entity;

import com.back.p67260811.domain.post.comment.entity.PostComment;
import com.back.p67260811.global.jpa.entity.BaseEntity;
import jakarta.persistence.CascadeType;
import jakarta.persistence.Entity;
import jakarta.persistence.OneToMany;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.util.ArrayList;
import java.util.List;

@Entity
@NoArgsConstructor
@AllArgsConstructor
@Getter
public class Post extends BaseEntity {
    private String title;
    private String content;

    public Post(String title, String content) {
        this.title = title;
        this.content = content;
    }

    @OneToMany(mappedBy = "post", cascade = {CascadeType.REMOVE, CascadeType.PERSIST}, orphanRemoval = true)
    private List<PostComment> comments = new ArrayList<>();


    public PostComment findCommentById(int id){
        return comments.stream()
                .filter(c -> c.getId() == id)
                .findFirst()
                .orElseThrow(()-> new IllegalArgumentException("해당 댓글이 존재하지 않습니다."));
    }

    public PostComment addComment(String content){
        PostComment postComment = new PostComment(content, this);
        this.comments.add(postComment);

        return postComment;
    }

    public void removeComment(int commentId) {
        comments.removeIf(comment -> comment.getId()==commentId);
    }

    public PostComment modifyComment(int id, String content){
        PostComment postComment = comments.stream()
                .filter(comment -> comment.getId()==id)
                .findFirst()
                .orElseThrow(()-> new IllegalArgumentException("해당 댓글이 존재하지 않습니다."));

        postComment.modify(content);

        return postComment;
    }

    public void update(String title, String content){
        this.title=title;
        this.content=content;
    }

}


