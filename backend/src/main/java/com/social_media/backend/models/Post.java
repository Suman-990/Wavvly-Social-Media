package com.social_media.backend.models;

import lombok.Builder;
import lombok.Data;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Data
@Document("posts")
@Builder
public class Post {
    @Id
    private String id;
    private String userId;
    private LocalDateTime uploadTime;
    private String caption;
    private String mediaUrl;
    private int hearts;
    @Builder.Default
    private List<Comment> comments = new ArrayList<>();

}
