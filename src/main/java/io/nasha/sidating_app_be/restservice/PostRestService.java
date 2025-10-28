package io.nasha.sidating_app_be.restservice;

import io.nasha.sidating_app_be.restdto.response.post.PostResponseDTO;
import io.nasha.sidating_app_be.restdto.request.post.CreatePostRequestDTO;
import io.nasha.sidating_app_be.restdto.request.post.UpdatePostRequestDTO;
import io.nasha.sidating_app_be.restdto.request.post.DeletePostRequestDTO;
import io.nasha.sidating_app_be.restdto.request.post.LikePostRequestDTO;
import java.util.List;
import java.util.UUID;

public interface PostRestService {
    List<PostResponseDTO> getAllPosts();
    List<PostResponseDTO> getPostByUserId(UUID userId);
    List<PostResponseDTO> getPostByDate(String dateString);
    List<PostResponseDTO> getPostByUserIdAndDate(UUID userId, String dateString);
    PostResponseDTO getPostById(UUID id);
    PostResponseDTO createPost(CreatePostRequestDTO createPostRequestDTO);
    PostResponseDTO updatePost(UpdatePostRequestDTO updatePostRequestDTO);
    boolean deletePost(DeletePostRequestDTO deletePostRequestDTO);
    boolean likePost(LikePostRequestDTO likePostRequestDTO);
}
