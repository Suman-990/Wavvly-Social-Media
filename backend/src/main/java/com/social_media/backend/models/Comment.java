package com.social_media.backend.models;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class Comment {
    private String userId;
    private String content;
}
