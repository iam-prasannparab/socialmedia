package com.devopslab.socialmedia;

import com.devopslab.socialmedia.dto.RegisterForm;
import com.devopslab.socialmedia.model.Post;
import com.devopslab.socialmedia.model.User;
import com.devopslab.socialmedia.service.PostService;
import com.devopslab.socialmedia.service.UserService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

@SpringBootTest
@Transactional
class PostServiceTest {

    @Autowired
    private PostService postService;

    @Autowired
    private UserService userService;

    @Test
    void createPostAppearsInFeedAndToggleLikeFlipsState() {
        String suffix = UUID.randomUUID().toString().replace("-", "");

        RegisterForm form = new RegisterForm();
        form.setUsername("testuser_" + suffix);
        form.setEmail("testuser_" + suffix + "@example.com");
        form.setDisplayName("Test User");
        form.setPassword("password123");
        form.setConfirmPassword("password123");

        User user = userService.register(form);

        Post post = postService.createPost("Hello from a uniquely named test user", user);
        assertTrue(post.getId() != null);

        boolean found = postService.feed().stream()
                .anyMatch(p -> p.getId().equals(post.getId()));
        assertTrue(found, "Created post should appear in the feed");

        assertEquals(0L, postService.likeCount(post.getId()));
        assertFalse(postService.isLikedBy(post.getId(), user));

        boolean liked = postService.toggleLike(post.getId(), user);
        assertTrue(liked, "First toggle should like the post");
        assertEquals(1L, postService.likeCount(post.getId()));
        assertTrue(postService.isLikedBy(post.getId(), user));

        boolean unliked = postService.toggleLike(post.getId(), user);
        assertFalse(unliked, "Second toggle should remove the like");
        assertEquals(0L, postService.likeCount(post.getId()));
        assertFalse(postService.isLikedBy(post.getId(), user));
    }
}
