package com.devopslab.socialmedia.service;

import com.devopslab.socialmedia.model.Comment;
import com.devopslab.socialmedia.model.Post;
import com.devopslab.socialmedia.model.User;
import com.devopslab.socialmedia.repository.CommentRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class CommentService {

    private final CommentRepository commentRepository;
    private final PostService postService;

    public CommentService(CommentRepository commentRepository, PostService postService) {
        this.commentRepository = commentRepository;
        this.postService = postService;
    }

    @Transactional
    public Comment addComment(Long postId, User author, String content) {
        if (content == null || content.isBlank()) {
            throw new IllegalArgumentException("Comment content is required");
        }
        String trimmed = content.trim();
        if (trimmed.length() > 300) {
            throw new IllegalArgumentException("Comment content must be at most 300 characters");
        }
        if (author == null) {
            throw new IllegalArgumentException("Author is required");
        }
        Post post = postService.byId(postId);
        Comment comment = new Comment();
        comment.setPost(post);
        comment.setAuthor(author);
        comment.setContent(trimmed);
        return commentRepository.save(comment);
    }

    @Transactional(readOnly = true)
    public List<Comment> listForPost(Long postId) {
        return commentRepository.findByPostIdOrderByCreatedAtAsc(postId);
    }
}
