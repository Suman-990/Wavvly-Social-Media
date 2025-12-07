package com.social_media.backend.services;

import com.social_media.backend.models.Comment;
import com.social_media.backend.models.Post;
import com.social_media.backend.models.User;
import com.social_media.backend.repository.PostRepository;
import com.social_media.backend.repository.UserRepository;
import lombok.AllArgsConstructor;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor

public class PostService {

    private final UserRepository userRepository;
    private final PostRepository postRepository;

    public Post makePost(Post post){
        User user = userRepository.findById(post.getUserId()).orElseThrow();
        if(user.getPosts() == null) {
            user.setPosts(new ArrayList<>());
        }
        user.getPosts().add(post);
        userRepository.save(user);
        return postRepository.save(post);
    }
    public Page<Post> getFeed(int page, int size){
        Pageable pageable = PageRequest.of(page,size, Sort.by("uploadTime").descending());
        return postRepository.findAllByOrderByUploadTimeDesc(pageable);
    }
    public void giveHeart(String postId){
        Post post = postRepository.findById(postId).orElseThrow();
        int hearts = post.getHearts() + 1;
        post.setHearts(hearts);
        postRepository.save(post);
    }
    public Comment addComment(String postId,String userId,String content){
        Post post = postRepository.findById(postId).orElseThrow();
        Comment comment = Comment.builder().userId(userId).content(content).build();
         post.getComments().add(comment);
         postRepository.save(post);
         return comment;
    }
    public void deletePost(String postId ,String userId){
        Post post = postRepository.findById(postId).orElseThrow();
        if(!post.getUserId().equals(userId)){
            throw new RuntimeException("Unauthorized");
        }
        User user = userRepository.findById(userId).orElseThrow();
        for(Post temp : user.getPosts()){
            if(temp.getId() == postId){ user.getPosts().remove(temp); break;}
        }
        userRepository.save(user);
        postRepository.deleteById(postId);
    }

}
