package com.devopslab.socialmedia.repository;

import com.devopslab.socialmedia.model.Post;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface PostRepository extends JpaRepository<Post, Long> {

    List<Post> findTop50ByOrderByCreatedAtDesc();

    List<Post> findByAuthorUsernameOrderByCreatedAtDesc(String username);
}
