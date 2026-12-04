package com.devopslab.socialmedia.service;

import com.devopslab.socialmedia.model.Like;
import com.devopslab.socialmedia.model.Post;
import com.devopslab.socialmedia.model.User;
import com.devopslab.socialmedia.repository.CommentRepository;
import com.devopslab.socialmedia.repository.LikeRepository;
import com.devopslab.socialmedia.repository.PostRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class PostService {

    private final PostRepository postRepository;
    private final LikeRepository likeRepository;
    private final CommentRepository commentRepository;

    public PostService(PostRepository postRepository,
                       LikeRepository likeRepository,
                       CommentRepository commentRepository) {
        this.postRepository = postRepository;
        this.likeRepository = likeRepository;
        this.commentRepository = commentRepository;
    }

    @Transactional
    public Post createPost(String content, User author) {
        if (content == null || content.isBlank()) {
            throw new IllegalArgumentException("Post content is required");
        }
        String trimmed = content.trim();
        if (trimmed.length() > 500) {
            throw new IllegalArgumentException("Post content must be at most 500 characters");
        }
        if (author == null) {
            throw new IllegalArgumentException("Author is required");
        }
        Post post = new Post();
        post.setContent(trimmed);
        post.setAuthor(author);
        return postRepository.save(post);
    }

    @Transactional(readOnly = true)
    public List<Post> feed() {
        return postRepository.findTop50ByOrderByCreatedAtDesc();
    }

    @Transactional(readOnly = true)
    public List<Post> postsByAuthor(String username) {
        if (username == null || username.isBlank()) {
            throw new IllegalArgumentException("Username is required");
        }
        return postRepository.findByAuthorUsernameOrderByCreatedAtDesc(username);
    }

    @Transactional(readOnly = true)
    public Post byId(Long id) {
        return postRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Post not found: " + id));
    }

    @Transactional
    public boolean toggleLike(Long postId, User user) {
        if (user == null) {
            throw new IllegalArgumentException("User is required");
        }
        Post post = byId(postId);
        return likeRepository.findByPostIdAndUserId(postId, user.getId())
                .map(existing -> {
                    likeRepository.delete(existing);
                    return false;
                })
                .orElseGet(() -> {
                    Like like = new Like();
                    like.setPost(post);
                    like.setUser(user);
                    likeRepository.save(like);
                    return true;
                });
    }

    @Transactional(readOnly = true)
    public long likeCount(Long postId) {
        return likeRepository.countByPostId(postId);
    }

    @Transactional(readOnly = true)
    public boolean isLikedBy(Long postId, User user) {
        if (user == null) {
            return false;
        }
        return likeRepository.existsByPostIdAndUserId(postId, user.getId());
    }

    @Transactional(readOnly = true)
    public long commentCount(Long postId) {
        return commentRepository.countByPostId(postId);
    }
}
