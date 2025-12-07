package com.social_media.backend.models;

import lombok.Builder;
import lombok.Data;
import org.springframework.data.annotation.Id;

@Data
@Builder
public class FriendRequest {
    @Id
    private String id;
    private String senderId;
    private String receiverId;
}
