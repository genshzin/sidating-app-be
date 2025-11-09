package io.nasha.sidating_app_be.restcontroller;

import io.nasha.sidating_app_be.restdto.request.post.CreatePostRequestDTO;
import io.nasha.sidating_app_be.restdto.request.post.DeletePostRequestDTO;
import io.nasha.sidating_app_be.restdto.request.post.LikePostRequestDTO;
import io.nasha.sidating_app_be.restdto.request.post.UpdatePostRequestDTO;
import io.nasha.sidating_app_be.restdto.response.post.PostResponseDTO;
import io.nasha.sidating_app_be.restservice.PostRestService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import static org.hamcrest.Matchers.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc(addFilters = false)
class PostRestControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private PostRestService postRestService;

    @Autowired
    private ObjectMapper objectMapper;

    private UUID existingUserId;
    private UUID existingPostId;
    private UUID fakeId;
    private PostResponseDTO postResponseDTO;
    private CreatePostRequestDTO createPostRequestDTO;
    private UpdatePostRequestDTO updatePostRequestDTO;
    private DeletePostRequestDTO deletePostRequestDTO;
    private LikePostRequestDTO likePostRequestDTO;

    @BeforeEach
    void setUp() {
        existingUserId = UUID.randomUUID();
        existingPostId = UUID.randomUUID();
        fakeId = UUID.randomUUID();

        postResponseDTO = PostResponseDTO.builder()
                .id(existingPostId)
                .userProfileId(existingUserId)
                .userProfileName("Muhammad Hafiz")
                .imageUrl("https://example.com/image.jpg")
                .caption("Test post")
                .createdAt(LocalDateTime.now())
                .likes(new ArrayList<>())
                .likeCount(0)
                .timeAgo("Just Now")
                .build();

        createPostRequestDTO = new CreatePostRequestDTO();
        createPostRequestDTO.setImageUrl("https://example.com/image.jpg");
        createPostRequestDTO.setCaption("Test post");

        updatePostRequestDTO = new UpdatePostRequestDTO();
        updatePostRequestDTO.setId(existingPostId);
        updatePostRequestDTO.setImageUrl("https://example.com/updated.jpg");
        updatePostRequestDTO.setCaption("Updated post");

        deletePostRequestDTO = new DeletePostRequestDTO();
        deletePostRequestDTO.setId(existingPostId);

        likePostRequestDTO = new LikePostRequestDTO();
        likePostRequestDTO.setId(existingPostId);
    }

    @Test
    void testGetAllPosts() throws Exception {
        List<PostResponseDTO> posts = List.of(postResponseDTO);
        when(postRestService.getAllPosts()).thenReturn(posts);

        mockMvc.perform(get("/api/posts"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value(200))
                .andExpect(jsonPath("$.message").value("Posts retrieved successfully"))
                .andExpect(jsonPath("$.data", hasSize(1)))
                .andExpect(jsonPath("$.data[0].caption").value("Test post"));

        verify(postRestService).getAllPosts();
    }

    @Test
    void testGetPostDetailFound() throws Exception {
        when(postRestService.getPostById(existingPostId)).thenReturn(postResponseDTO);

        mockMvc.perform(get("/api/posts/" + existingPostId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value(200))
                .andExpect(jsonPath("$.message").value("Post retrieved successfully"))
                .andExpect(jsonPath("$.data.id").value(existingPostId.toString()))
                .andExpect(jsonPath("$.data.caption").value("Test post"));

        verify(postRestService).getPostById(existingPostId);
    }

    @Test
    void testGetPostDetailNotFound() throws Exception {
        when(postRestService.getPostById(fakeId)).thenReturn(null);

        mockMvc.perform(get("/api/posts/" + fakeId))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.message").value("Post with id " + fakeId + " not found"))
                .andExpect(jsonPath("$.data").doesNotExist());

        verify(postRestService).getPostById(fakeId);
    }

    @Test
    void testCreatePostSuccess() throws Exception {
        when(postRestService.createPost(any(CreatePostRequestDTO.class))).thenReturn(postResponseDTO);

        mockMvc.perform(post("/api/posts/create")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(createPostRequestDTO)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value(200))
                .andExpect(jsonPath("$.message").value("Post created successfully"))
                .andExpect(jsonPath("$.data.caption").value("Test post"));

        verify(postRestService).createPost(any(CreatePostRequestDTO.class));
    }

    // create post no longer returns 500 path in controller when service returns null.
    @Test
    void testCreatePostValidationError() throws Exception {
        createPostRequestDTO.setImageUrl("");
        createPostRequestDTO.setCaption("");

        mockMvc.perform(post("/api/posts/create")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(createPostRequestDTO)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.message").isString());

        verify(postRestService, never()).createPost(any(CreatePostRequestDTO.class));
    }

    @Test
    void testUpdatePostSuccess() throws Exception {
        when(postRestService.updatePost(any(UpdatePostRequestDTO.class))).thenReturn(postResponseDTO);

        mockMvc.perform(put("/api/posts/update")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(updatePostRequestDTO)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value(200))
                .andExpect(jsonPath("$.message").value("Post updated successfully"))
                .andExpect(jsonPath("$.data.caption").value("Test post"));

        verify(postRestService).updatePost(any(UpdatePostRequestDTO.class));
    }

    @Test
    void testUpdatePostFail() throws Exception {
        when(postRestService.updatePost(any(UpdatePostRequestDTO.class))).thenReturn(null);

        mockMvc.perform(put("/api/posts/update")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(updatePostRequestDTO)))
                .andExpect(status().isInternalServerError())
                .andExpect(jsonPath("$.status").value(500))
                .andExpect(jsonPath("$.message").value(containsString("Failed to update post")));

        verify(postRestService).updatePost(any(UpdatePostRequestDTO.class));
    }

    @Test
    void testUpdatePostUnauthorized() throws Exception {
        when(postRestService.updatePost(any(UpdatePostRequestDTO.class))).thenThrow(new SecurityException("not allowed"));

        mockMvc.perform(put("/api/posts/update")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(updatePostRequestDTO)))
                .andExpect(status().isInternalServerError())
                .andExpect(jsonPath("$.status").value(500))
                .andExpect(jsonPath("$.message").value(containsString("not authorized")));

        verify(postRestService).updatePost(any(UpdatePostRequestDTO.class));
    }

    @Test
    void testUpdatePostValidationError() throws Exception {
        updatePostRequestDTO.setId(null);

        mockMvc.perform(put("/api/posts/update")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(updatePostRequestDTO)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400));

        verify(postRestService, never()).updatePost(any(UpdatePostRequestDTO.class));
    }

    @Test
    void testDeletePostSuccess() throws Exception {
        when(postRestService.deletePost(any(DeletePostRequestDTO.class))).thenReturn(true);

        mockMvc.perform(delete("/api/posts/delete")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(deletePostRequestDTO)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value(200))
                .andExpect(jsonPath("$.message").value(containsString("deleted successfully")));

        verify(postRestService).deletePost(any(DeletePostRequestDTO.class));
    }

    @Test
    void testDeletePostFail() throws Exception {
        when(postRestService.deletePost(any(DeletePostRequestDTO.class))).thenReturn(false);

        mockMvc.perform(delete("/api/posts/delete")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(deletePostRequestDTO)))
                .andExpect(status().isInternalServerError())
                .andExpect(jsonPath("$.status").value(500))
                .andExpect(jsonPath("$.message").value(containsString("Failed to delete post")));

        verify(postRestService).deletePost(any(DeletePostRequestDTO.class));
    }

    @Test
    void testDeletePostUnauthorized() throws Exception {
        when(postRestService.deletePost(any(DeletePostRequestDTO.class))).thenThrow(new SecurityException("not allowed"));

        mockMvc.perform(delete("/api/posts/delete")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(deletePostRequestDTO)))
                .andExpect(status().isInternalServerError())
                .andExpect(jsonPath("$.status").value(500))
                .andExpect(jsonPath("$.message").value(containsString("not authorized")));

        verify(postRestService).deletePost(any(DeletePostRequestDTO.class));
    }

    @Test
    void testDeletePostValidationError() throws Exception {
        deletePostRequestDTO.setId(null);

        mockMvc.perform(delete("/api/posts/delete")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(deletePostRequestDTO)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400));

        verify(postRestService, never()).deletePost(any(DeletePostRequestDTO.class));
    }

    @Test
    void testLikePostSuccess() throws Exception {
        when(postRestService.likePost(any(LikePostRequestDTO.class))).thenReturn(true);

        mockMvc.perform(post("/api/posts/like")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(likePostRequestDTO)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value(200))
                .andExpect(jsonPath("$.message").value("Post like successfully"));

        verify(postRestService).likePost(any(LikePostRequestDTO.class));
    }

    @Test
    void testLikePostFail() throws Exception {
        when(postRestService.likePost(any(LikePostRequestDTO.class))).thenReturn(false);

        mockMvc.perform(post("/api/posts/like")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(likePostRequestDTO)))
                .andExpect(status().isInternalServerError())
                .andExpect(jsonPath("$.status").value(500))
                .andExpect(jsonPath("$.message").value("Failed to like post: post not found"));

        verify(postRestService).likePost(any(LikePostRequestDTO.class));
    }

    @Test
    void testLikePostValidationError() throws Exception {
        likePostRequestDTO.setId(null);

        mockMvc.perform(post("/api/posts/like")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(likePostRequestDTO)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400));

        verify(postRestService, never()).likePost(any(LikePostRequestDTO.class));
    }

   
}
