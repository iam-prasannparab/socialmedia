package com.devopslab.socialmedia.web;

import com.devopslab.socialmedia.dto.PostForm;
import com.devopslab.socialmedia.dto.PostView;
import com.devopslab.socialmedia.model.Post;
import com.devopslab.socialmedia.model.User;
import com.devopslab.socialmedia.service.PostService;
import com.devopslab.socialmedia.service.UserService;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import java.util.List;
import java.util.stream.Collectors;

@Controller
public class FeedController {

    private final PostService postService;
    private final UserService userService;

    public FeedController(PostService postService, UserService userService) {
        this.postService = postService;
        this.userService = userService;
    }

    @GetMapping({"/", "/feed"})
    public String feed(Authentication authentication, Model model) {
        User currentUser = resolveUser(authentication);
        List<PostView> posts = postService.feed().stream()
                .map(post -> toView(post, currentUser))
                .collect(Collectors.toList());
        model.addAttribute("posts", posts);
        if (!model.containsAttribute("postForm")) {
            model.addAttribute("postForm", new PostForm());
        }
        return "feed";
    }

    private PostView toView(Post post, User currentUser) {
        return new PostView(
                post,
                postService.likeCount(post.getId()),
                postService.commentCount(post.getId()),
                postService.isLikedBy(post.getId(), currentUser)
        );
    }

    private User resolveUser(Authentication authentication) {
        if (authentication == null || !authentication.isAuthenticated()) {
            return null;
        }
        try {
            return userService.findByUsername(authentication.getName());
        } catch (IllegalArgumentException ex) {
            return null;
        }
    }
}
