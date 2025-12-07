package com.social_media.backend.controllers;

import com.social_media.backend.dto.LoginRequestDto;
import com.social_media.backend.dto.SuggestedFriendsResponse;
import com.social_media.backend.models.*;
import com.social_media.backend.repository.UserRepository;
import com.social_media.backend.services.*;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class UserController {

    private final UserService userService;
    private final PostService postService;
    private final UserRepository userRepository;
    private final ChatService chatService;
    private final JwtService jwtService;
    private final OtpService otpService;
    private final PasswordEncoder passwordEncoder;

    @PostMapping("/register/send-otp")
    public ResponseEntity<String> sendOtp(@RequestParam String email){
        if(!email.matches("^[\\w-\\.]+@([\\w-]+\\.)+[\\w-]{2,4}$")){
            return ResponseEntity.badRequest().body("Invalid email");
        }
        if(userRepository.findByEmail(email).isPresent()){
            return ResponseEntity.badRequest().body("Email already registered");
        }
        otpService.sendOtp(email);
        return ResponseEntity.ok("Otp sent to" + email);
    }

    @PostMapping("/register/verify-otp")
    public ResponseEntity<String> verifyAndRegister(
            @RequestParam String email,
            @RequestParam String code,
            @RequestParam String username,
            @RequestParam String password
    ){
        if(!otpService.verifyOtp(email,code)){
            return ResponseEntity.badRequest().body(null);
        }


        User user = User.builder()
                .email(email)
                .username(username)
                .displayName(username)
                .password(passwordEncoder.encode(password))
                .verified(true)
                .build();

        User saved = userRepository.save(user);
        String token = jwtService.generateToken(user);
        return ResponseEntity.ok(token);
    }

    @PostMapping("/login")
    public ResponseEntity<String> loginUser(@RequestBody LoginRequestDto dto){
        User user = userService.loginUser(dto);
        String token = jwtService.generateToken(user);
        return ResponseEntity.ok(token);
    }

    @GetMapping("/getuserbyuserid")
    public ResponseEntity<User> getUserByUserId(@RequestParam  String userId){
        return ResponseEntity.ok(userRepository.findById(userId).orElseThrow());
    }

    @GetMapping("/getuserbyusername")
    public ResponseEntity<List<User>> getUserByUsername(@RequestParam String username){
        return ResponseEntity.ok(userRepository.findByUsername(username).orElseThrow());
    }

    @GetMapping("/checkiffriends")
    public boolean checkIfFriends(@RequestParam String userId1, @RequestParam String userId2){
        User user1 = userRepository.findById(userId1).orElseThrow();
        User user2 = userRepository.findById(userId2).orElseThrow();
        return user1.getFriends().contains(user2) || user2.getFriends().contains(user1);
    }

    @PostMapping("/sendfriendreq")
    public ResponseEntity<FriendRequest> sendFriendReq(@RequestParam String senderId,@RequestParam String receiverId){
        return ResponseEntity.ok(userService.sendFriendReq(senderId,receiverId));
    }

    @PostMapping("/getallrequests")
    public ResponseEntity<List<FriendRequest>> getAllRequests(@RequestParam String receiverId){
        return ResponseEntity.ok(userService.getAllRequests(receiverId));
    }

    @PostMapping("/acceptrequest")
    public ResponseEntity<String> acceptRequest(@RequestParam String friendReqId){
        userService.acceptRequest(friendReqId);
        return ResponseEntity.ok("Friend request accepted");
    }

    @PostMapping("/removefriend")
    public ResponseEntity<String> removeFriend(@RequestParam String user1,@RequestParam String user2){
        userService.removeFriend(user1,user2);
        return ResponseEntity.ok("Friend removed");
    }

    @PostMapping("/post")
    public ResponseEntity<Post> makePost(@RequestBody Post post){
        return ResponseEntity.ok(postService.makePost(post));
    }

    @DeleteMapping("/deletepost/{postId}")
    public ResponseEntity<String> deletePost(@PathVariable String postId, @RequestParam String userId){
        postService.deletePost(postId,userId);
        User user = userRepository.findById(userId).orElseThrow();
        user.getPosts().removeIf(post -> post.getId().equals(postId));
        userRepository.save(user);
        return ResponseEntity.ok("Post deleted");
    }

    @GetMapping("/getuserposts/{userId}")
    public List<Post> getUserPosts(@PathVariable String userId){
        User user = userRepository.findById(userId).orElseThrow();
        return user.getPosts();
    }

    @GetMapping("/getfeed")
    public Page<Post> getFeed(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size
    ){
        return postService.getFeed(page, size);
    }

    @PostMapping("/addcomment")
    public ResponseEntity<Comment> addComment(@RequestParam String postId,@RequestParam String userId,@RequestParam String content){
        return ResponseEntity.ok(postService.addComment(postId,userId,content));
    }

    @PutMapping("/giveheart")
    public ResponseEntity<String> giveHeart(@RequestParam String postId){
        postService.giveHeart(postId);
        return ResponseEntity.ok("Gave one heart");
    }

    @PutMapping("/updatepfp/{userId}")
    public ResponseEntity<String> updatepfp(@PathVariable String userId,@RequestParam String url){
        User user = userRepository.findById(userId).orElseThrow();
        user.setPfpUrl(url);
        userRepository.save(user);
        return ResponseEntity.ok("pfp updated");
    }

    @PutMapping("/updatepronounce/{userId}")
    public ResponseEntity<String> updatePronounce(@PathVariable String userId,@RequestParam String pronounce){
        User user = userRepository.findById(userId).orElseThrow();
        user.setPronouns(pronounce);
        userRepository.save(user);
        return ResponseEntity.ok("updated");
    }

    @PutMapping("/updateabout/{userId}")
    public ResponseEntity<String> updateAbout(@PathVariable String userId,@RequestParam String about){
        User user = userRepository.findById(userId).orElseThrow();
        user.setAbout(about);
        userRepository.save(user);
        return ResponseEntity.ok("updated");
    }

    @PutMapping("/updatedisplayname/{userId}")
    public ResponseEntity<String> updateDisplayName(@PathVariable String userId, @RequestParam String displayName){
        User user = userRepository.findById(userId).orElseThrow();
        user.setDisplayName(displayName);
        userRepository.save(user);
        return ResponseEntity.ok("Display name updated");
    }

    @PostMapping("/chat/send")
    public Message sendMessage(@RequestParam String senderId,
                               @RequestParam String receiverId,
                               @RequestParam String content){
        return chatService.sendMessage(senderId,receiverId,content);
    }

    @GetMapping("/chat/messages")
    public List<Message> getMessages(@RequestParam String user1, @RequestParam String user2){
        return chatService.getMessages(user1,user2);
    }

    @GetMapping("/suggestedfriends")
    public ResponseEntity<SuggestedFriendsResponse> getSuggestedFriends(
            @RequestParam String userId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {

        return ResponseEntity.ok(userService.getSuggestedFriends(userId, page, size));
    }

    @GetMapping("/getfriendscount/{userId}")
    public int getFriendsCount(@PathVariable String userId){
        User user = userRepository.findById(userId).orElseThrow(()-> new RuntimeException("Invalid id"));
        return user.getFriends().size();
    }

    @GetMapping("/getmutualcount")
    public int getMutualCount(@RequestParam String userId1 , @RequestParam String userId2){
        User user1 = userRepository.findById(userId1).orElseThrow();
        User user2 = userRepository.findById(userId2).orElseThrow();
        return userService.calculateMutualFriends(user1,user2);
    }

    @GetMapping("/getpostcount/{userId}")
    public int getPostCount(@PathVariable String userId){
        User user = userRepository.findById(userId).orElseThrow();
        return user.getPosts().size();
    }
}

