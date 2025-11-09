package io.nasha.sidating_app_be.restservice;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

import io.nasha.sidating_app_be.model.UserProfile;
import io.nasha.sidating_app_be.repository.UserProfileRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import io.nasha.sidating_app_be.model.Post;
import io.nasha.sidating_app_be.repository.PostRepository;
import io.nasha.sidating_app_be.restdto.request.post.CreatePostRequestDTO;
import io.nasha.sidating_app_be.restdto.request.post.DeletePostRequestDTO;
import io.nasha.sidating_app_be.restdto.request.post.LikePostRequestDTO;
import io.nasha.sidating_app_be.restdto.request.post.UpdatePostRequestDTO;
import io.nasha.sidating_app_be.restdto.response.post.*;
import io.nasha.sidating_app_be.security.jwt.JwtUtils;
import org.springframework.security.core.userdetails.UsernameNotFoundException;

@Service
public class PostRestServiceImpl implements PostRestService {

    @Autowired
    private PostRepository postRepository;

    @Autowired
    private UserProfileRepository userProfileRepository;

    @Autowired
    private JwtUtils jwtUtils;

    private UserProfile getAuthenticatedUser() {
        String currentUsername = jwtUtils.getCurrentUsername();
        UserProfile authUser = userProfileRepository.findByUsername(currentUsername);
        if (authUser == null) {
            throw new UsernameNotFoundException("Authenticated user not found.");
        }
        return authUser;
    }

    @Override
    public List<PostResponseDTO> getAllPosts() {
        List<Post> posts = postRepository.findAll();
        return posts.stream()
                .map(this::mapToPostResponseDTO)
                .collect(Collectors.toList());
    }

    @Override
    public List<PostResponseDTO> getPostByUserId(UUID userId) {
        List<Post> posts = postRepository.findByUserProfileId(userId);
        return posts.stream()
                .map(this::mapToPostResponseDTO)
                .collect(Collectors.toList());
    }

    @Override
    public List<PostResponseDTO> getPostByDate(String dateString) {
        LocalDate date = LocalDate.parse(dateString, DateTimeFormatter.ofPattern("yyyy-MM-dd"));
        LocalDateTime startOfDay = date.atStartOfDay();
        LocalDateTime endOfDay = date.atTime(23, 59, 59, 999_999_999);

        List<Post> posts = postRepository.findByCreatedAtBetween(startOfDay, endOfDay);
        return posts.stream()
                .map(this::mapToPostResponseDTO)
                .collect(Collectors.toList());
    }

    @Override
    public List<PostResponseDTO> getPostByUserIdAndDate(UUID userId, String dateString) {
        LocalDate date = LocalDate.parse(dateString, DateTimeFormatter.ofPattern("yyyy-MM-dd"));
        LocalDateTime startOfDay = date.atStartOfDay();
        LocalDateTime endOfDay = date.atTime(23, 59, 59, 999_999_999);

        List<Post> posts = postRepository.findByUserProfileIdAndCreatedAtBetween(userId, startOfDay, endOfDay);
        return posts.stream()
                .map(this::mapToPostResponseDTO)
                .collect(Collectors.toList());
    }

    @Override
    public PostResponseDTO getPostById(UUID id) {
        Post post = postRepository.findById(id).orElse(null);
        if (post == null) {
            return null;
        }
        return mapToPostResponseDTO(post);
    }

    @Override
    public PostResponseDTO createPost(CreatePostRequestDTO dto) {
        UserProfile userProfile = getAuthenticatedUser();
        Post post = Post.builder()
                .id(UUID.randomUUID())
                .userProfile(userProfile)
                .userProfileId(userProfile.getId())
                .imageUrl(dto.getImageUrl())
                .caption(dto.getCaption())
                .createdAt(LocalDateTime.now())
                .build();
        post = postRepository.save(post);
        return mapToPostResponseDTO(post);
    }

    @Override
    public PostResponseDTO updatePost(UpdatePostRequestDTO dto) {
        Post post = postRepository.findById(dto.getId()).orElse(null);
        if (post == null) {
            return null;
        }
        UserProfile authUser = getAuthenticatedUser();
        boolean isOwner = authUser.getId().equals(post.getUserProfileId());
        if (!isOwner) {
            throw new SecurityException("You are not authorized to edit this post");
        }
        if (dto.getImageUrl() != null) {
            post.setImageUrl(dto.getImageUrl());
        }
        if (dto.getCaption() != null) {
            post.setCaption(dto.getCaption());
        }
        post = postRepository.save(post);
        return mapToPostResponseDTO(post);
    }

    @Override
    public boolean deletePost(DeletePostRequestDTO dto) {
        Post post = postRepository.findById(dto.getId()).orElse(null);
        if (post == null) {
            return false;
        }
        UserProfile authUser = getAuthenticatedUser();
        boolean isOwner = authUser.getId().equals(post.getUserProfileId());
        if (!isOwner) {
            throw new SecurityException("You are not authorized to delete this post");
        }
        postRepository.delete(post);
        return true;
    }

    @Override
    public boolean likePost(LikePostRequestDTO dto) {
        Post post = postRepository.findById(dto.getId()).orElse(null);
        if (post == null) {
            return false;
        }
        UserProfile user = getAuthenticatedUser();
        if (post.getLikes() != null && post.getLikes().stream().anyMatch(u -> u.getId().equals(user.getId()))) {
            return true; // Sudah like, tidak perlu tambah lagi
        }
        if (post.getLikes() == null) {
            post.setLikes(new ArrayList<>());
        }
        post.getLikes().add(user);
        postRepository.save(post);
        return true;
    }

    private PostResponseDTO mapToPostResponseDTO(Post post) {
        String userProfileName = "Unknown User";
        if (post.getUserProfile() != null) {
            userProfileName = post.getUserProfile().getName();
        }

        String timeAgo = "Unknown time";
        if (post.getCreatedAt() != null) {
            LocalDateTime now = LocalDateTime.now();
            long hours = ChronoUnit.HOURS.between(post.getCreatedAt(), now);
            long days = ChronoUnit.DAYS.between(post.getCreatedAt(), now);
            long weeks = days / 7;
            long months = days / 30;
            long years = days / 365;

            if (hours < 1) {
                timeAgo = "Just Now";
            } else if (hours < 24) {
                timeAgo = hours + " hour" + (hours > 1 ? "s" : "") + " ago";
            } else if (days < 7) {
                timeAgo = days + " day" + (days > 1 ? "s" : "") + " ago";
            } else if (weeks < 4) {
                timeAgo = weeks + " week" + (weeks > 1 ? "s" : "") + " ago";
            } else if (months < 12) {
                timeAgo = months + " month" + (months > 1 ? "s" : "") + " ago";
            } else {
                timeAgo = years + " year" + (years > 1 ? "s" : "") + " ago";
            }
        }

        List<String> likes = new ArrayList<>();
        if (post.getLikes() != null) {
            for (UserProfile user : post.getLikes()) {
                likes.add(user.getNickname());
            }
        }

        return PostResponseDTO.builder()
                .id(post.getId())
                .userProfileId(post.getUserProfileId())
                .userProfileName(userProfileName)
                .imageUrl(post.getImageUrl())
                .caption(post.getCaption())
                .createdAt(post.getCreatedAt())
                .likes(likes)
                .likeCount(likes.size())
                .timeAgo(timeAgo)
                .build();
    }
}