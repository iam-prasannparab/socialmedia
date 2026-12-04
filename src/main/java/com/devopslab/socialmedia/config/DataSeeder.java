package com.devopslab.socialmedia.config;

import com.devopslab.socialmedia.model.Comment;
import com.devopslab.socialmedia.model.Like;
import com.devopslab.socialmedia.model.Post;
import com.devopslab.socialmedia.model.User;
import com.devopslab.socialmedia.repository.CommentRepository;
import com.devopslab.socialmedia.repository.LikeRepository;
import com.devopslab.socialmedia.repository.PostRepository;
import com.devopslab.socialmedia.repository.UserRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.time.temporal.ChronoUnit;

@Component
@Profile("dev")
public class DataSeeder implements CommandLineRunner {

    private final UserRepository userRepository;
    private final PostRepository postRepository;
    private final CommentRepository commentRepository;
    private final LikeRepository likeRepository;
    private final PasswordEncoder passwordEncoder;

    public DataSeeder(UserRepository userRepository,
                      PostRepository postRepository,
                      CommentRepository commentRepository,
                      LikeRepository likeRepository,
                      PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.postRepository = postRepository;
        this.commentRepository = commentRepository;
        this.likeRepository = likeRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public void run(String... args) {
        if (userRepository.count() != 0) {
            return;
        }

        User alice = createUser("alice", "alice@example.com", "Alice", "Coffee, code and clean architecture.");
        User bob = createUser("bob", "bob@example.com", "Bob", "Backend developer. Loves databases.");
        User carol = createUser("carol", "carol@example.com", "Carol", "Frontend fan and occasional writer.");

        Instant now = Instant.now();

        Post p1 = createPost(alice, "Hello MiniConnect! This is my first post.", now.minus(6, ChronoUnit.HOURS));
        Post p2 = createPost(bob, "Spring Boot 3.2 is a joy to work with.", now.minus(5, ChronoUnit.HOURS));
        Post p3 = createPost(carol, "Server-rendered pages are underrated.", now.minus(4, ChronoUnit.HOURS));
        Post p4 = createPost(alice, "Remember: USER and LIKE are reserved words.", now.minus(3, ChronoUnit.HOURS));
        Post p5 = createPost(bob, "Coffee count today: 3. Code quality: improving.", now.minus(2, ChronoUnit.HOURS));
        Post p6 = createPost(carol, "Shipping a tiny app end to end feels great.", now.minus(1, ChronoUnit.HOURS));

        addComment(p1, bob, "Welcome aboard, Alice!");
        addComment(p1, carol, "Nice to see you here.");
        addComment(p2, alice, "Agreed, the profiles are clean.");
        addComment(p3, bob, "Especially for small teams.");
        addComment(p4, carol, "Good reminder for schema design.");
        addComment(p5, alice, "Keep it going!");
        addComment(p6, bob, "Nice work, Carol.");

        addLike(p1, bob);
        addLike(p1, carol);
        addLike(p2, alice);
        addLike(p2, carol);
        addLike(p3, alice);
        addLike(p4, bob);
        addLike(p4, carol);
        addLike(p5, carol);
        addLike(p6, alice);
        addLike(p6, bob);
    }

    private User createUser(String username, String email, String displayName, String bio) {
        User user = new User();
        user.setUsername(username);
        user.setEmail(email);
        user.setDisplayName(displayName);
        user.setBio(bio);
        user.setPasswordHash(passwordEncoder.encode("password123"));
        return userRepository.save(user);
    }

    private Post createPost(User author, String content, Instant createdAt) {
        Post post = new Post();
        post.setAuthor(author);
        post.setContent(content);
        post.setCreatedAt(createdAt);
        return postRepository.save(post);
    }

    private void addComment(Post post, User author, String content) {
        Comment comment = new Comment();
        comment.setPost(post);
        comment.setAuthor(author);
        comment.setContent(content);
        commentRepository.save(comment);
    }

    private void addLike(Post post, User user) {
        Like like = new Like();
        like.setPost(post);
        like.setUser(user);
        likeRepository.save(like);
    }
}
