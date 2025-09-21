package io.nasha.sidating_app_be.service;

import java.util.List;
import java.util.UUID;

import io.nasha.sidating_app_be.dto.post.CreatePostDto;
import io.nasha.sidating_app_be.dto.post.ReadPostDto;
import io.nasha.sidating_app_be.dto.post.UpdatePostDto;
import io.nasha.sidating_app_be.model.Post;

public interface PostService {

    Post createPost(CreatePostDto createPostDto);
    List<ReadPostDto> getAllPost(UUID userId, String sort);
    ReadPostDto getPost(UUID id);
    Post updatePost(UpdatePostDto updatePostDto);
    Post deletePost(UUID id);
    Post likePost(UUID postId, UUID userId);
}