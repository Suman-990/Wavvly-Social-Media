package com.social_media.backend.models;

import lombok.Builder;
import lombok.Data;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

@Data
@Builder
@Document("users")
public class User implements UserDetails {
    @Id
    private String userId;
    @Indexed(unique = true)
    private String email;
    private String username;
    private String displayName;
    private String pronouns;
    private String about;
    private boolean verified;
    private String password;
    @Builder.Default
    private List<String> friends = new ArrayList<>();
    @Builder.Default
    private List<FriendRequest> pendingRequests = new ArrayList<>();
    private String pfpUrl;
    @Builder.Default
    private List<Post> posts = new ArrayList<>();

    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        return List.of();
    }

    @Override
    public String getUsername() {
        return email; // For Spring Security
    }

    @Override
    public boolean isAccountNonExpired() {
        return true;
    }

    @Override
    public boolean isAccountNonLocked() {
        return true;
    }

    @Override
    public boolean isCredentialsNonExpired() {
        return true;
    }

    @Override
    public boolean isEnabled() {
        return true;
    }
}

