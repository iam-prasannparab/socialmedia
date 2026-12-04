package com.devopslab.socialmedia.dto;

import com.devopslab.socialmedia.model.Post;
import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public class PostView {

    private final Post post;
    private final long likeCount;
    private final long commentCount;
    private final boolean likedByMe;
}
