// package io.nasha.sidating_app_be.controller;

// import io.nasha.sidating_app_be.dto.post.CreatePostDto;
// import io.nasha.sidating_app_be.dto.post.ReadPostDto;
// import io.nasha.sidating_app_be.dto.post.UpdatePostDto;
// import io.nasha.sidating_app_be.model.Post;
// import io.nasha.sidating_app_be.model.UserProfile;
// import io.nasha.sidating_app_be.service.PostService;
// import io.nasha.sidating_app_be.service.UserProfileService;

// import org.junit.jupiter.api.BeforeEach;
// import org.junit.jupiter.api.Test;
// import org.springframework.beans.factory.annotation.Autowired;
// import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
// import org.springframework.boot.test.context.SpringBootTest;
// import org.springframework.boot.test.mock.mockito.MockBean;
// import org.springframework.http.MediaType;
// import org.springframework.test.web.servlet.MockMvc;

// import java.time.LocalDate;
// import java.time.LocalDateTime;
// import java.util.ArrayList;
// import java.util.List;
// import java.util.UUID;

// import static org.hamcrest.Matchers.*;
// import static org.mockito.ArgumentMatchers.any;
// import static org.mockito.ArgumentMatchers.anyString;
// import static org.mockito.ArgumentMatchers.eq;
// import static org.mockito.Mockito.*;
// import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
// import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

// @SpringBootTest
// @AutoConfigureMockMvc
// class PostControllerTest {

//     @Autowired
//     private MockMvc mockMvc;

//     @MockBean
//     private PostService postService;

//     @MockBean
//     private UserProfileService userProfileService;

//     private UUID existingUserId;
//     private UUID fakeUserId;
//     private UUID existingPostId;
//     private Post post;
//     private UserProfile user;
//     private ReadPostDto postDto;

//     @BeforeEach
//     void setup() {
//         existingUserId = UUID.randomUUID();
//         fakeUserId = UUID.randomUUID(); 
//         existingPostId = UUID.randomUUID();

//         user = UserProfile.builder()
//                 .id(existingUserId)
//                 .name("Muhammad Hafiz")
//                 .nickname("hafiz")
//                 .birthdate(LocalDate.of(2004, 8, 10))
//                 .hobbies("coding")
//                 .gender("MALE")
//                 .bio("Information System Student.")
//                 .email("hafiz@example.com")
//                 .phoneNumber("08123456789")
//                 .interests("Technology, Startups, AI")
//                 .createdAt(LocalDateTime.now())
//                 .updatedAt(LocalDateTime.now())
//                 .isActive(true)
//                 .build();

//         post = Post.builder()
//                 .id(existingPostId)
//                 .userProfileId(existingUserId)
//                 .caption("Initial post")
//                 .createdAt(LocalDateTime.now())
//                 .userProfile(user) 
//                 .likes(new ArrayList<>())
//                 .build();
                
//         postDto = ReadPostDto.builder()
//                 .id(existingPostId)
//                 .userProfileId(existingUserId)
//                 .userProfileName(user.getName())
//                 .caption("Initial post")
//                 .createdAt(LocalDateTime.now())
//                 .likes(new ArrayList<>())
//                 .likeCount(0)
//                 .timeAgo("Just Now")
//                 .build();

//         List<UserProfile> profiles = List.of(user);
//         List<ReadPostDto> postDtos = List.of(postDto);

//         // when(userProfileService.getAllUserProfile()).thenReturn(profiles);
//         when(userProfileService.getUserProfile(existingUserId)).thenReturn(user);
        
//         when(postService.getAllPost(any(), anyString())).thenReturn(postDtos);
//         when(postService.getPost(existingPostId)).thenReturn(postDto);
//         when(postService.getPost(any(UUID.class))).thenAnswer(invocation -> {
//             UUID id = invocation.getArgument(0);
//             return existingPostId.equals(id) ? postDto : null;
//         });
        
//         when(postService.createPost(any(CreatePostDto.class))).thenAnswer(invocation -> {
//             CreatePostDto dto = invocation.getArgument(0);
//             if (dto != null && existingUserId.equals(dto.getUserProfileId())) {
//                 return post;
//             }
//             return null;
//         });
        
//         when(postService.createPost(argThat(dto -> 
//             dto != null && fakeUserId.equals(dto.getUserProfileId())))).thenReturn(null);
        
//         when(postService.updatePost(any(UpdatePostDto.class))).thenAnswer(invocation -> {
//             UpdatePostDto dto = invocation.getArgument(0);
//             if (dto != null && existingUserId.equals(dto.getUserProfileId())) {
//                 return post;
//             }
//             return null;
//         });
        
//         when(postService.updatePost(argThat(dto -> 
//             dto != null && fakeUserId.equals(dto.getUserProfileId())))).thenReturn(null);
        
//         when(postService.deletePost(existingPostId)).thenReturn(post);
//         when(postService.deletePost(argThat(id -> !existingPostId.equals(id)))).thenReturn(null);
        
//         when(postService.likePost(eq(existingPostId), eq(existingUserId))).thenReturn(post);
//         when(postService.likePost(eq(existingPostId), eq(fakeUserId))).thenReturn(null);
//     }

//     @Test
//     void testGetAllPosts() throws Exception {
//         mockMvc.perform(get("/posts").param("userId", existingUserId.toString()))
//                 .andExpect(status().isOk())
//                 .andExpect(view().name("post/view-all")) 
//                 .andExpect(model().attributeExists("posts"))
//                 .andExpect(model().attributeExists("userProfiles")) 
//                 .andExpect(model().attribute("posts", hasSize(1)))
//                 .andExpect(model().attribute("userProfiles", hasSize(1))) 
//                 .andExpect(model().attributeExists("selectedUserId"))
//                 .andExpect(model().attributeExists("selectedSort"));
//     }

//     @Test
//     void testGetPostByIdFound() throws Exception {
//         mockMvc.perform(get("/posts/" + existingPostId))
//                 .andExpect(status().isOk())
//                 .andExpect(view().name("post/detail")) 
//                 .andExpect(model().attributeExists("post"));
//     }

//     @Test
//     void testGetPostByIdNotFound() throws Exception {
//         UUID fakePostId = UUID.randomUUID();
//         mockMvc.perform(get("/posts/" + fakePostId))
//                 .andExpect(status().isOk())
//                 .andExpect(view().name("error/404"))
//                 .andExpect(model().attributeExists("title"))
//                 .andExpect(model().attributeExists("message"));
//     }

//     @Test
//     void testFormCreatePost() throws Exception {
//         mockMvc.perform(get("/posts/create"))
//                 .andExpect(status().isOk())
//                 .andExpect(view().name("post/form")) 
//                 .andExpect(model().attributeExists("createPostDto"))
//                 .andExpect(model().attributeExists("userProfiles"))
//                 .andExpect(model().attribute("isEdit", false));
//     }

//     @Test
//     void testCreatePostSuccess() throws Exception {
//         mockMvc.perform(post("/posts/create")
//                 .contentType(MediaType.APPLICATION_FORM_URLENCODED)
//                 .param("userProfileId", existingUserId.toString())
//                 .param("imageUrl", "https://example.com/image.jpg")
//                 .param("caption", "Test post"))
//                 .andExpect(status().is3xxRedirection())
//                 .andExpect(redirectedUrl("/posts"));
        
//         verify(postService).createPost(any(CreatePostDto.class));
//     }

//     @Test
//     void testCreatePostFail() throws Exception {
//         when(postService.createPost(any(CreatePostDto.class))).thenReturn(null);
        
//         mockMvc.perform(post("/posts/create")
//                 .contentType(MediaType.APPLICATION_FORM_URLENCODED)
//                 .param("userProfileId", fakeUserId.toString()) 
//                 .param("imageUrl", "https://example.com/image.jpg")
//                 .param("caption", "Invalid post"))
//                 .andExpect(status().is3xxRedirection())
//                 .andExpect(redirectedUrl("/posts"));
        
//         verify(postService).createPost(any(CreatePostDto.class));
//     }

//     @Test
//     void testCreatePostWithValidationErrors() throws Exception {
//         mockMvc.perform(post("/posts/create")
//                 .contentType(MediaType.APPLICATION_FORM_URLENCODED)
//                 .param("userProfileId", "") 
//                 .param("imageUrl", "")
//                 .param("caption", ""))
//                 .andExpect(status().isOk())
//                 .andExpect(view().name("post/form"))
//                 .andExpect(model().attribute("isEdit", false));
//     }

//     @Test
//     void testFormUpdatePostFound() throws Exception {
//         mockMvc.perform(get("/posts/update/" + existingPostId))
//                 .andExpect(status().isOk())
//                 .andExpect(view().name("post/form")) 
//                 .andExpect(model().attributeExists("updatePostDto"))
//                 .andExpect(model().attributeExists("userProfiles"))
//                 .andExpect(model().attribute("isEdit", true));
//     }

//     @Test
//     void testFormUpdatePostNotFound() throws Exception {
//         UUID fakePostId = UUID.randomUUID();
//         mockMvc.perform(get("/posts/update/" + fakePostId))
//                 .andExpect(status().isOk())
//                 .andExpect(view().name("error/404"))
//                 .andExpect(model().attributeExists("title"))
//                 .andExpect(model().attributeExists("message"));
//     }

//     @Test
//     void testUpdatePostSuccess() throws Exception {
//         mockMvc.perform(post("/posts/update/" + existingPostId)
//                 .contentType(MediaType.APPLICATION_FORM_URLENCODED)
//                 .param("id", existingPostId.toString())
//                 .param("userProfileId", existingUserId.toString())
//                 .param("imageUrl", "https://example.com/updated-image.jpg")
//                 .param("caption", "Updated Post"))
//                 .andExpect(status().is3xxRedirection())
//                 .andExpect(redirectedUrl("/posts"));
        
//         verify(postService).updatePost(any(UpdatePostDto.class));
//     }

//     @Test
//     void testUpdatePostFail() throws Exception {
//         when(postService.updatePost(any(UpdatePostDto.class))).thenReturn(null);
        
//         mockMvc.perform(post("/posts/update/" + existingPostId)
//                 .contentType(MediaType.APPLICATION_FORM_URLENCODED)
//                 .param("id", existingPostId.toString())
//                 .param("userProfileId", fakeUserId.toString())
//                 .param("imageUrl", "https://example.com/invalid-image.jpg")
//                 .param("caption", "Invalid update"))
//                 .andExpect(status().is3xxRedirection())
//                 .andExpect(redirectedUrl("/posts"));
        
//         verify(postService).updatePost(any(UpdatePostDto.class));
//     }

//     @Test
//     void testUpdatePostWithValidationErrors() throws Exception {
//         mockMvc.perform(post("/posts/update/" + existingPostId)
//                 .contentType(MediaType.APPLICATION_FORM_URLENCODED)
//                 .param("id", "") 
//                 .param("userProfileId", "")
//                 .param("imageUrl", "")
//                 .param("caption", ""))
//                 .andExpect(status().isOk())
//                 .andExpect(view().name("post/form"))
//                 .andExpect(model().attribute("isEdit", true));
//     }

//     @Test
//     void testDeletePostFound() throws Exception {
//         mockMvc.perform(post("/posts/delete/" + existingPostId)
//                 .contentType(MediaType.APPLICATION_FORM_URLENCODED)
//                 .param("_method", "delete"))
//                 .andExpect(status().is3xxRedirection())
//                 .andExpect(redirectedUrl("/posts"));
        
//         verify(postService).deletePost(existingPostId);
//     }

//     @Test
//     void testDeletePostNotFound() throws Exception {
//         UUID fakePostId = UUID.randomUUID();
//         mockMvc.perform(post("/posts/delete/" + fakePostId)
//                 .contentType(MediaType.APPLICATION_FORM_URLENCODED)
//                 .param("_method", "delete"))
//                 .andExpect(status().is3xxRedirection())
//                 .andExpect(redirectedUrl("/posts"));
        
//         verify(postService).deletePost(fakePostId);
//     }

//     @Test
//     void testDeletePostUsingDeleteMapping() throws Exception {
//         mockMvc.perform(delete("/posts/delete/" + existingPostId))
//                 .andExpect(status().is3xxRedirection())
//                 .andExpect(redirectedUrl("/posts"));
        
//         verify(postService).deletePost(existingPostId);
//     }

//     @Test
//     void testDeletePostUsingDeleteMappingNotFound() throws Exception {
//         UUID fakePostId = UUID.randomUUID();
//         mockMvc.perform(delete("/posts/delete/" + fakePostId))
//                 .andExpect(status().is3xxRedirection())
//                 .andExpect(redirectedUrl("/posts"));
        
//         verify(postService).deletePost(fakePostId);
//     }

//     @Test
//     void testLikePostSuccess() throws Exception {
//         mockMvc.perform(post("/posts/" + existingPostId + "/like")
//                 .param("userId", existingUserId.toString()))
//                 .andExpect(status().is3xxRedirection())
//                 .andExpect(redirectedUrl("/posts/" + existingPostId));
        
//         verify(postService).likePost(existingPostId, existingUserId);
//     }

//     @Test
//     void testLikePostFail() throws Exception {
//         mockMvc.perform(post("/posts/" + existingPostId + "/like") 
//                 .param("userId", fakeUserId.toString())) 
//                 .andExpect(status().is3xxRedirection())
//                 .andExpect(redirectedUrl("/posts/" + existingPostId)); 
        
//         verify(postService).likePost(existingPostId, fakeUserId);
//     }

//     @Test
//     void testGetAllPostsWithDifferentSortAndUser() throws Exception {
//         mockMvc.perform(get("/posts")
//                 .param("userId", existingUserId.toString())
//                 .param("sort", "asc"))
//                 .andExpect(status().isOk())
//                 .andExpect(view().name("post/view-all"))
//                 .andExpect(model().attributeExists("posts"))
//                 .andExpect(model().attribute("selectedSort", "asc"));
//     }

//     @Test
//     void testGetAllPostsWithoutParams() throws Exception {
//         mockMvc.perform(get("/posts"))
//                 .andExpect(status().isOk())
//                 .andExpect(view().name("post/view-all"))
//                 .andExpect(model().attributeExists("posts"))
//                 .andExpect(model().attribute("selectedSort", "desc"));
//     }
// }