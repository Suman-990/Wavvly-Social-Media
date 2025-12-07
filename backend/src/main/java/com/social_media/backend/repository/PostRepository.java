package com.social_media.backend.repository;

import com.social_media.backend.models.Post;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.List;
import java.util.Optional;

public interface PostRepository extends MongoRepository<Post,String> {
    Optional<List<Post>> findByUserId(String userId);
    Page<Post> findAllByOrderByUploadTimeDesc(Pageable pageable);
}
