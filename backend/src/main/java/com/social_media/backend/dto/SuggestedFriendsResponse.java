package com.social_media.backend.dto;

import com.social_media.backend.models.User;
import lombok.Builder;
import lombok.Data;
import java.util.List;

@Data
@Builder
public class SuggestedFriendsResponse {
    private List<User> suggestedUsers;
    private int currentPage;
    private int totalPages;
    private long totalUsers;
    private boolean hasNext;
}
