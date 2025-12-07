package com.social_media.backend.repository;

import com.social_media.backend.models.FriendRequest;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.List;
import java.util.Optional;

public interface FriendRequestRepository extends MongoRepository<FriendRequest,String> {
 Optional<FriendRequest> findBySenderIdAndReceiverId(String senderId, String receiverId);
 Optional<FriendRequest> findByReceiverIdAndSenderId(String receiverId, String senderId);
 Optional<List<FriendRequest>> findByReceiverId(String receiverId);
}
