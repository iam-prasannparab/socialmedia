package com.devopslab.socialmedia.web;

import com.devopslab.socialmedia.dto.CommentForm;
import com.devopslab.socialmedia.dto.PostForm;
import com.devopslab.socialmedia.dto.PostView;
import com.devopslab.socialmedia.model.Post;
import com.devopslab.socialmedia.model.User;
import com.devopslab.socialmedia.service.CommentService;
import com.devopslab.socialmedia.service.PostService;
import com.devopslab.socialmedia.service.UserService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class PostController {

    private final PostService postService;
    private final CommentService commentService;
    private final UserService userService;

    public PostController(PostService postService,
                          CommentService commentService,
                          UserService userService) {
        this.postService = postService;
        this.commentService = commentService;
        this.userService = userService;
    }

    @PostMapping("/posts")
    public String createPost(@Valid @ModelAttribute("postForm") PostForm form,
                             BindingResult bindingResult,
                             Authentication authentication,
                             RedirectAttributes redirectAttributes) {
        if (bindingResult.hasErrors()) {
            redirectAttributes.addFlashAttribute("error", "Post content must be between 1 and 500 characters");
            return "redirect:/feed";
        }
        try {
            User author = requireUser(authentication);
            postService.createPost(form.getContent(), author);
        } catch (IllegalArgumentException ex) {
            redirectAttributes.addFlashAttribute("error", ex.getMessage());
        }
        return "redirect:/feed";
    }

    @GetMapping("/posts/{id}")
    public String postDetail(@PathVariable Long id, Authentication authentication, Model model) {
        User currentUser = resolveUser(authentication);
        Post post = postService.byId(id);
        PostView view = new PostView(
                post,
                postService.likeCount(post.getId()),
                postService.commentCount(post.getId()),
                postService.isLikedBy(post.getId(), currentUser)
        );
        model.addAttribute("post", view);
        model.addAttribute("comments", commentService.listForPost(id));
        if (!model.containsAttribute("commentForm")) {
            model.addAttribute("commentForm", new CommentForm());
        }
        return "post-detail";
    }

    @PostMapping("/posts/{id}/comments")
    public String addComment(@PathVariable Long id,
                             @Valid @ModelAttribute("commentForm") CommentForm form,
                             BindingResult bindingResult,
                             Authentication authentication,
                             RedirectAttributes redirectAttributes) {
        if (bindingResult.hasErrors()) {
            redirectAttributes.addFlashAttribute("error", "Comment must be between 1 and 300 characters");
            return "redirect:/posts/" + id;
        }
        try {
            User author = requireUser(authentication);
            commentService.addComment(id, author, form.getContent());
        } catch (IllegalArgumentException ex) {
            redirectAttributes.addFlashAttribute("error", ex.getMessage());
        }
        return "redirect:/posts/" + id;
    }

    @PostMapping("/posts/{id}/like")
    public String toggleLike(@PathVariable Long id,
                             Authentication authentication,
                             HttpServletRequest request,
                             RedirectAttributes redirectAttributes) {
        try {
            User currentUser = requireUser(authentication);
            postService.toggleLike(id, currentUser);
        } catch (IllegalArgumentException ex) {
            redirectAttributes.addFlashAttribute("error", ex.getMessage());
        }
        String referer = request.getHeader("Referer");
        if (referer != null && !referer.isBlank()) {
            return "redirect:" + referer;
        }
        return "redirect:/feed";
    }

    private User requireUser(Authentication authentication) {
        User user = resolveUser(authentication);
        if (user == null) {
            throw new IllegalArgumentException("You must be logged in");
        }
        return user;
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
