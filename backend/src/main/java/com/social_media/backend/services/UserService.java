package com.social_media.backend.services;

import com.social_media.backend.dto.LoginRequestDto;
import com.social_media.backend.dto.SuggestedFriendsResponse;
import com.social_media.backend.models.FriendRequest;
import com.social_media.backend.models.User;
import com.social_media.backend.repository.FriendRequestRepository;
import com.social_media.backend.repository.UserRepository;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class UserService {

    private final PasswordEncoder passwordEncoder;
    private final UserRepository userRepository;
    private final FriendRequestRepository friendRequestRepository;

    public User loginUser(LoginRequestDto dto){
        if(!userRepository.findByEmail(dto.getEmail()).isPresent()){
            throw new RuntimeException("Email not registered");
        }
        User user = userRepository.findByEmail(dto.getEmail())
                .orElseThrow(()-> new RuntimeException("couldnt find user"));
        if(!passwordEncoder.matches(dto.getPassword(), user.getPassword())){
            throw new RuntimeException("Invalid Credentials");
        }
        return user;
    }
    public FriendRequest sendFriendReq(String senderId,String receiverId){
        if(friendRequestRepository.findBySenderIdAndReceiverId(senderId,receiverId).isPresent()
                ||friendRequestRepository.findByReceiverIdAndSenderId(senderId,receiverId).isPresent()){
            throw new RuntimeException("A request is already made");
        }
        FriendRequest friendRequest = FriendRequest.builder()
                .senderId(senderId)
                .receiverId(receiverId)
                .build();
        return friendRequestRepository.save(friendRequest);
    }
    public List<FriendRequest> getAllRequests(String receiverId){
        return friendRequestRepository.findByReceiverId(receiverId)
                .orElse(new ArrayList<>());
    }
    public void removeFriend(String userId1,String userId2){
        User user1 = userRepository.findById(userId1).orElseThrow();
        User user2 = userRepository.findById(userId2).orElseThrow();
        user1.getFriends().remove(userId2);
        user2.getFriends().remove(userId1);
        userRepository.save(user1);
        userRepository.save(user2);
    }
    public void acceptRequest(String friendRequestId){
        FriendRequest friendRequest = friendRequestRepository.findById(friendRequestId)
                .orElseThrow(() -> new RuntimeException("Couldnt fetch"));
        User sender = userRepository.findById(friendRequest.getSenderId()).orElseThrow();
        User receiver = userRepository.findById(friendRequest.getReceiverId()).orElseThrow();
        sender.getFriends().add(receiver.getUserId());
        receiver.getFriends().add(sender.getUserId());
        friendRequestRepository.deleteById(friendRequestId);
        userRepository.save(sender);
        userRepository.save(receiver);
    }

    public SuggestedFriendsResponse getSuggestedFriends(String userId, int page, int size) {

        User currentUser = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));

        Pageable pageable = PageRequest.of(page, size);
        Page<User> allUsersPage = userRepository.findUsersExcludingFriendsAndSelf(
                userId,
                currentUser.getFriends(),
                pageable
        );

        List<User> suggestedUsers = allUsersPage.getContent().stream()
                .map(user -> {

                    int mutualFriendsCount = calculateMutualFriends(currentUser, user);
                    return new UserWithMutualCount(user, mutualFriendsCount);
                })
                .sorted((u1, u2) -> Integer.compare(u2.getMutualCount(), u1.getMutualCount())) //desc
                .map(UserWithMutualCount::getUser)
                .collect(Collectors.toList());

        return SuggestedFriendsResponse.builder()
                .suggestedUsers(suggestedUsers)
                .currentPage(page)
                .totalPages(allUsersPage.getTotalPages())
                .totalUsers(allUsersPage.getTotalElements())
                .hasNext(allUsersPage.hasNext())
                .build();
    }

    public int calculateMutualFriends(User user1, User user2) {
        if (user1.getFriends() == null || user2.getFriends() == null) {
            return 0;
        }

        Set<String> user1FriendIds = user1.getFriends().stream()
                .collect(Collectors.toSet());

        return (int) user2.getFriends().stream()
                .filter(user1FriendIds::contains)
                .count();
    }

    @Getter
    @AllArgsConstructor
    private static class UserWithMutualCount {
        private User user;
        private int mutualCount;
    }

}

