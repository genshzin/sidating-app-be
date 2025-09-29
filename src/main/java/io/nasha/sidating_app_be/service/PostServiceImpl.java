package io.nasha.sidating_app_be.service;

import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import io.nasha.sidating_app_be.dto.post.CreatePostDto;
import io.nasha.sidating_app_be.dto.post.ReadPostDto;
import io.nasha.sidating_app_be.dto.post.UpdatePostDto;
import io.nasha.sidating_app_be.model.Post;
import io.nasha.sidating_app_be.model.UserProfile;
import io.nasha.sidating_app_be.repository.PostRepository;
import io.nasha.sidating_app_be.repository.UserProfileRepository;

@Service
public class PostServiceImpl implements PostService {
    
    @Autowired
    private PostRepository postRepository;
    
    @Autowired
    private UserProfileRepository userProfileRepository;
    

    @Override
    public Post createPost(CreatePostDto createPostDto) {
        Optional<UserProfile> optionalUserProfile = userProfileRepository.findById(createPostDto.getUserProfileId());
        if (optionalUserProfile.isEmpty()) {
            return null;
        }
        
        Post post = Post.builder()
                .id(UUID.randomUUID())
                .userProfileId(createPostDto.getUserProfileId())
                .userProfile(optionalUserProfile.get())
                .imageUrl(createPostDto.getImageUrl())
                .caption(createPostDto.getCaption())
                .build();
                
        return postRepository.save(post);
    }

    @Override
    public List<ReadPostDto> getAllPost(UUID userId, String sort) {
        List<Post> posts = postRepository.findAll();
        
        if (userId != null) {
            posts = posts.stream()
                .filter(post -> post.getUserProfileId().equals(userId) && post.getDeletedAt() == null)
                .collect(Collectors.toList());
        } else {
            posts = posts.stream()
                .filter(post -> post.getDeletedAt() == null)
                .collect(Collectors.toList());
        }
        
        if ("asc".equalsIgnoreCase(sort)) {
            posts.sort(Comparator.comparing(Post::getCreatedAt));
        } else {
            posts.sort(Comparator.comparing(Post::getCreatedAt).reversed());
        }
        
        return posts.stream()
                .map(this::convertToReadPostDto)
                .collect(Collectors.toList());
    }

    @Override
    public ReadPostDto getPost(UUID id) {
        Optional<Post> optionalPost = postRepository.findById(id);
        if (optionalPost.isPresent() && optionalPost.get().getDeletedAt() == null) {
            return convertToReadPostDto(optionalPost.get());
        }
        return null;
    }

    @Override
    public Post updatePost(UpdatePostDto updatePostDto) {
        Optional<Post> optionalPost = postRepository.findById(updatePostDto.getId());
        if (optionalPost.isEmpty() || optionalPost.get().getDeletedAt() != null) {
            return null;
        }
        
        Optional<UserProfile> optionalUserProfile = userProfileRepository.findById(updatePostDto.getUserProfileId());
        if (optionalUserProfile.isEmpty()) {
            return null;
        }
        
        Post updatedPost = optionalPost.get().toBuilder()
                .userProfileId(updatePostDto.getUserProfileId())
                .userProfile(optionalUserProfile.get())
                .imageUrl(updatePostDto.getImageUrl())
                .caption(updatePostDto.getCaption())
                .build();

        return postRepository.save(updatedPost);
    }

    @Override
    public Post deletePost(UUID id) {
        Optional<Post> optionalPost = postRepository.findById(id);
        if (optionalPost.isEmpty() || optionalPost.get().getDeletedAt() != null) {
            return null;
        }
        
        Post post = optionalPost.get();
        post.setDeletedAt(LocalDateTime.now());
        return postRepository.save(post);
    }

    @Override
    public Post likePost(UUID postId, UUID userId) {
        Optional<Post> optionalPost = postRepository.findById(postId);
        if (optionalPost.isEmpty() || optionalPost.get().getDeletedAt() != null) {
            return null;
        }
        
        Optional<UserProfile> optionalUser = userProfileRepository.findById(userId);
        if (optionalUser.isEmpty()) {
            return null;
        }
        
        Post post = optionalPost.get();
        UserProfile user = optionalUser.get();
        
        if (post.getLikes() == null) {
            post.setLikes(new ArrayList<>());
        }

        boolean alreadyLiked = post.getLikes().stream()
            .anyMatch(u -> u.getId().equals(userId));
            
        if (!alreadyLiked) {
            post.getLikes().add(user);
        } else {
            post.getLikes().removeIf(u -> u.getId().equals(userId));
        }

        return postRepository.save(post);
    }
    
    private ReadPostDto convertToReadPostDto(Post post) {
        int likeCount = post.getLikes() != null ? post.getLikes().size() : 0;
        
        List<String> likeNames = new ArrayList<>();
        if (post.getLikes() != null) {
            likeNames = post.getLikes().stream()
                .map(UserProfile::getName)
                .collect(Collectors.toList());
        }
        
        String timeAgo = calculateTimeAgo(post.getCreatedAt());
        
        return ReadPostDto.builder()
            .id(post.getId())
            .userProfileId(post.getUserProfileId())
            .userProfileName(post.getUserProfile() != null ? post.getUserProfile().getName() : "")
            .imageUrl(post.getImageUrl())
            .caption(post.getCaption())
            .createdAt(post.getCreatedAt())
            .likes(likeNames)
            .likeCount(likeCount)
            .timeAgo(timeAgo)
            .build();
    }
    
    private String calculateTimeAgo(LocalDateTime createdAt) {
        LocalDateTime now = LocalDateTime.now();
        long hours = ChronoUnit.HOURS.between(createdAt, now);
        long days = ChronoUnit.DAYS.between(createdAt, now);
        long weeks = days / 7;
        long months = ChronoUnit.MONTHS.between(createdAt, now);
        
        if (hours < 1) {
            return "Just Now";
        } else if (hours <= 24) {
            return "1 day ago";
        } else if (days <= 7) {
            return "1 week ago";
        } else if (weeks <= 4) {
            return "1 month ago";
        } else if (months <= 11) {
            return "1 year ago";
        } else {
            return ChronoUnit.YEARS.between(createdAt, now) + " years ago";
        }
    }
}
