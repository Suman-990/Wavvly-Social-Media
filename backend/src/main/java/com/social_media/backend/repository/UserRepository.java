package com.social_media.backend.repository;

import com.social_media.backend.models.User;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.data.mongodb.repository.Query;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public interface UserRepository extends MongoRepository<User,String> {
    @Override
    Optional<User> findById(String s);
    Optional<User> findByEmail(String email);
    Optional<List<User>> findByUsername(String username);
    @Query("{ 'userId': { $ne: ?0, $nin: ?1 } }")
    Page<User> findUsersExcludingFriendsAndSelf(String userId, List<String> friendIds, Pageable pageable);

}
