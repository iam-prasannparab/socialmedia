package com.devopslab.socialmedia.web;

import com.devopslab.socialmedia.dto.PostView;
import com.devopslab.socialmedia.model.User;
import com.devopslab.socialmedia.service.PostService;
import com.devopslab.socialmedia.service.UserService;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

import java.util.List;
import java.util.stream.Collectors;

@Controller
public class ProfileController {

    private final PostService postService;
    private final UserService userService;

    public ProfileController(PostService postService, UserService userService) {
        this.postService = postService;
        this.userService = userService;
    }

    @GetMapping("/users/{username}")
    public String profile(@PathVariable String username, Authentication authentication, Model model) {
        User profileUser = userService.findByUsername(username);
        User currentUser = resolveUser(authentication);
        List<PostView> posts = postService.postsByAuthor(username).stream()
                .map(post -> new PostView(
                        post,
                        postService.likeCount(post.getId()),
                        postService.commentCount(post.getId()),
                        postService.isLikedBy(post.getId(), currentUser)))
                .collect(Collectors.toList());
        model.addAttribute("profileUser", profileUser);
        model.addAttribute("posts", posts);
        return "profile";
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
