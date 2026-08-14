package com.back.p67260811.domain.post.post.service;

import com.back.p67260811.domain.post.comment.entity.PostComment;
import com.back.p67260811.domain.post.post.entity.Post;
import com.back.p67260811.domain.post.post.repository.PostRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class PostService {

    private final PostRepository postRepository;

    public Post write(String title, String content) {
        Post post = new Post(title, content);
        postRepository.save(post);

        return post;
    }

    public void deleteComment(Post post, int commentId) {
        post.removeComment(commentId);
    }

    public List<Post> findAll(){
        return postRepository.findAll().reversed();
    }
    public long count() {
        return postRepository.count();
    }

    public Optional<Post> findById(int id) {
        return this.postRepository.findById(id);
    }

    public void flush(){
        postRepository.flush();
    }

    public PostComment modifyComment(Post post, int commentId, String content) {
        return post.modifyComment(commentId,content);
    }

    public PostComment writeComment(Post post, String content) {
        return post.addComment(content);
    }

    public void delete(int id) {
        postRepository.deleteById(id);
    }

    public void modify(Post post, String title, String content) {
        post.update(title,content);
    }
}
