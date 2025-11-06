// package io.nasha.sidating_app_be.service;

// import io.nasha.sidating_app_be.dto.post.CreatePostDto;
// import io.nasha.sidating_app_be.dto.post.ReadPostDto;
// import io.nasha.sidating_app_be.dto.post.UpdatePostDto;
// import io.nasha.sidating_app_be.model.Post;
// import io.nasha.sidating_app_be.model.UserProfile;
// import io.nasha.sidating_app_be.repository.PostRepository;
// import io.nasha.sidating_app_be.repository.UserProfileRepository;
// import org.junit.jupiter.api.BeforeEach;
// import org.junit.jupiter.api.Test;
// import org.junit.jupiter.api.extension.ExtendWith;
// import org.mockito.InjectMocks;
// import org.mockito.Mock;
// import org.mockito.junit.jupiter.MockitoExtension;

// import java.time.LocalDate;
// import java.time.LocalDateTime;
// import java.util.ArrayList;
// import java.util.List;
// import java.util.Optional;
// import java.util.UUID;

// import static org.junit.jupiter.api.Assertions.*;
// import static org.mockito.ArgumentMatchers.any;
// import static org.mockito.Mockito.*;

// @ExtendWith(MockitoExtension.class)
// class PostServiceTest {

//     @Mock
//     private PostRepository postRepository;
    
//     @Mock
//     private UserProfileRepository userProfileRepository;
    
//     @InjectMocks
//     private PostServiceImpl postService;

//     private UUID existingUserId;
//     private UUID fakeUserId;
//     private UUID existingPostId;
//     private Post post;
//     private UserProfile user;
//     private CreatePostDto createPostDto;
//     private UpdatePostDto updatePostDto;

//     @BeforeEach
//     void setUp() {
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
//                 .imageUrl("https://example.com/image.jpg")
//                 .caption("Initial post")
//                 .createdAt(LocalDateTime.now())
//                 .userProfile(user)
//                 .likes(new ArrayList<>())
//                 .build();

//         createPostDto = CreatePostDto.builder()
//                 .userProfileId(existingUserId)
//                 .imageUrl("https://example.com/image.jpg")
//                 .caption("Initial post")
//                 .build();
                
//         updatePostDto = UpdatePostDto.builder()
//                 .id(existingPostId)
//                 .userProfileId(existingUserId)
//                 .imageUrl("https://example.com/updated-image.jpg")
//                 .caption("Updated post")
//                 .build();
//     }

//     @Test
//     void testCreatePost() {
//         when(userProfileRepository.findById(existingUserId)).thenReturn(Optional.of(user));
//         when(postRepository.save(any(Post.class))).thenReturn(post);
        
//         Post result = postService.createPost(createPostDto);
        
//         assertNotNull(result);
//         assertEquals(existingPostId, result.getId());
//         assertEquals("Initial post", result.getCaption());
        
//         verify(userProfileRepository).findById(existingUserId);
//         verify(postRepository).save(any(Post.class));
//     }
    
//     @Test
//     void testCreatePostWithInvalidUser() {
//         CreatePostDto invalidUserDto = CreatePostDto.builder()
//                 .userProfileId(fakeUserId)
//                 .imageUrl("https://example.com/image.jpg")
//                 .caption("Invalid user post")
//                 .build();
                
//         when(userProfileRepository.findById(fakeUserId)).thenReturn(Optional.empty());
        
//         Post result = postService.createPost(invalidUserDto);
        
//         assertNull(result);
//         verify(userProfileRepository).findById(fakeUserId);
//         verify(postRepository, never()).save(any(Post.class));
//     }

//     @Test
//     void testGetAllPosts() {
//         List<Post> posts = List.of(post);
//         when(postRepository.findAll()).thenReturn(posts);
        
//         List<ReadPostDto> resultDesc = postService.getAllPost(null, "desc");
//         List<ReadPostDto> resultAsc = postService.getAllPost(null, "asc");
//         List<ReadPostDto> userResultDesc = postService.getAllPost(existingUserId, "desc");
//         List<ReadPostDto> userResultAsc = postService.getAllPost(existingUserId, "asc");
        
//         assertEquals(1, resultDesc.size());
//         assertEquals(1, resultAsc.size());
//         assertEquals(1, userResultDesc.size());
//         assertEquals(1, userResultAsc.size());
        
//         verify(postRepository, times(4)).findAll();
//     }

//     @Test
//     void testGetPost() {
//         when(postRepository.findById(existingPostId)).thenReturn(Optional.of(post));
//         when(postRepository.findById(fakeUserId)).thenReturn(Optional.empty());
        
//         ReadPostDto result = postService.getPost(existingPostId);
//         ReadPostDto nullResult = postService.getPost(fakeUserId);
        
//         assertNotNull(result);
//         assertNull(nullResult);
        
//         verify(postRepository).findById(existingPostId);
//         verify(postRepository).findById(fakeUserId);
//     }

//     @Test
//     void testUpdatePost() {
//         when(postRepository.findById(existingPostId)).thenReturn(Optional.of(post));
//         when(userProfileRepository.findById(existingUserId)).thenReturn(Optional.of(user));
//         when(postRepository.save(any(Post.class))).thenReturn(post);
        
//         Post result = postService.updatePost(updatePostDto);
        
//         assertNotNull(result);
        
//         verify(postRepository).findById(existingPostId);
//         verify(userProfileRepository).findById(existingUserId);
//         verify(postRepository).save(any(Post.class));
//     }
    
//     @Test
//     void testUpdatePostNotFound() {
//         UpdatePostDto nonExistentDto = UpdatePostDto.builder()
//                 .id(fakeUserId)
//                 .userProfileId(existingUserId)
//                 .imageUrl("https://example.com/image.jpg")
//                 .caption("Won't update")
//                 .build();
                
//         when(postRepository.findById(fakeUserId)).thenReturn(Optional.empty());
        
//         Post result = postService.updatePost(nonExistentDto);
        
//         assertNull(result);
//         verify(postRepository).findById(fakeUserId);
//         verify(postRepository, never()).save(any(Post.class));
//     }
    
//     @Test
//     void testUpdatePostWithInvalidUser() {
//         UpdatePostDto invalidUserDto = UpdatePostDto.builder()
//                 .id(existingPostId)
//                 .userProfileId(fakeUserId)
//                 .imageUrl("https://example.com/image.jpg")
//                 .caption("Invalid user")
//                 .build();
                
//         when(postRepository.findById(existingPostId)).thenReturn(Optional.of(post));
//         when(userProfileRepository.findById(fakeUserId)).thenReturn(Optional.empty());
        
//         Post result = postService.updatePost(invalidUserDto);
        
//         assertNull(result);
//         verify(postRepository).findById(existingPostId);
//         verify(userProfileRepository).findById(fakeUserId);
//         verify(postRepository, never()).save(any(Post.class));
//     }

//     @Test
//     void testDeletePost() {
//         when(postRepository.findById(existingPostId)).thenReturn(Optional.of(post));
//         when(postRepository.save(any(Post.class))).thenAnswer(invocation -> {
//             Post savedPost = invocation.getArgument(0);
//             savedPost.setDeletedAt(LocalDateTime.now());
//             return savedPost;
//         });
        
//         Post result = postService.deletePost(existingPostId);
        
//         assertNotNull(result);
//         assertNotNull(result.getDeletedAt());
//         verify(postRepository).findById(existingPostId);
//         verify(postRepository).save(post);
//     }
    
//     @Test
//     void testDeletePostNotFound() {
//         when(postRepository.findById(fakeUserId)).thenReturn(Optional.empty());
        
//         Post result = postService.deletePost(fakeUserId);
        
//         assertNull(result);
//         verify(postRepository).findById(fakeUserId);
//         verify(postRepository, never()).save(any(Post.class));
//     }

//     @Test
//     void testLikePost() {
//         when(postRepository.findById(existingPostId)).thenReturn(Optional.of(post));
//         when(userProfileRepository.findById(existingUserId)).thenReturn(Optional.of(user));
//         when(postRepository.save(any(Post.class))).thenAnswer(invocation -> {
//             Post savedPost = invocation.getArgument(0);
//             if (!savedPost.getLikes().contains(user)) {
//                 savedPost.getLikes().add(user);
//             } else {
//                 savedPost.getLikes().remove(user);
//             }
//             return savedPost;
//         });
        
//         Post likeResult = postService.likePost(existingPostId, existingUserId);
        
//         assertNotNull(likeResult);
        
//         Post unlikeResult = postService.likePost(existingPostId, existingUserId);
        
//         assertNotNull(unlikeResult);
       
//         verify(postRepository, times(2)).findById(existingPostId);
//         verify(userProfileRepository, times(2)).findById(existingUserId);
//         verify(postRepository, times(2)).save(any(Post.class));
//     }
    
//     @Test
//     void testLikePostNotFound() {
//         when(postRepository.findById(fakeUserId)).thenReturn(Optional.empty());
        
//         Post result = postService.likePost(fakeUserId, existingUserId);
        
//         assertNull(result);
//         verify(postRepository).findById(fakeUserId);
//         verify(userProfileRepository, never()).findById(any(UUID.class));
//         verify(postRepository, never()).save(any(Post.class));
//     }
    
//     @Test
//     void testLikePostInvalidUser() {
//         when(postRepository.findById(existingPostId)).thenReturn(Optional.of(post));
//         when(userProfileRepository.findById(fakeUserId)).thenReturn(Optional.empty());
        
//         Post result = postService.likePost(existingPostId, fakeUserId);
        
//         assertNull(result);
//         verify(postRepository).findById(existingPostId);
//         verify(userProfileRepository).findById(fakeUserId);
//         verify(postRepository, never()).save(any(Post.class));
//     }

//     @Test
//     void testGetAllPostsWithDeletedPosts() {
//         Post deletedPost = Post.builder()
//                 .id(UUID.randomUUID())
//                 .userProfileId(existingUserId)
//                 .imageUrl("https://example.com/deleted.jpg")
//                 .caption("Deleted post")
//                 .createdAt(LocalDateTime.now())
//                 .deletedAt(LocalDateTime.now())
//                 .userProfile(user)
//                 .likes(new ArrayList<>())
//                 .build();
                
//         List<Post> posts = List.of(post, deletedPost);
//         when(postRepository.findAll()).thenReturn(posts);
        
//         List<ReadPostDto> result = postService.getAllPost(null, "desc");
        
//         assertEquals(1, result.size());
//         verify(postRepository).findAll();
//     }

//     @Test
//     void testGetPostWithDeletedPost() {
//         Post deletedPost = Post.builder()
//                 .id(existingPostId)
//                 .userProfileId(existingUserId)
//                 .deletedAt(LocalDateTime.now())
//                 .build();
                
//         when(postRepository.findById(existingPostId)).thenReturn(Optional.of(deletedPost));
        
//         ReadPostDto result = postService.getPost(existingPostId);
        
//         assertNull(result);
//         verify(postRepository).findById(existingPostId);
//     }

//     @Test
//     void testUpdatePostAlreadyDeleted() {
//         Post deletedPost = Post.builder()
//                 .id(existingPostId)
//                 .userProfileId(existingUserId)
//                 .deletedAt(LocalDateTime.now())
//                 .build();
                
//         when(postRepository.findById(existingPostId)).thenReturn(Optional.of(deletedPost));
        
//         Post result = postService.updatePost(updatePostDto);
        
//         assertNull(result);
//         verify(postRepository).findById(existingPostId);
//         verify(postRepository, never()).save(any(Post.class));
//     }

//     @Test
//     void testDeletePostAlreadyDeleted() {
//         Post deletedPost = Post.builder()
//                 .id(existingPostId)
//                 .userProfileId(existingUserId)
//                 .deletedAt(LocalDateTime.now())
//                 .build();
                
//         when(postRepository.findById(existingPostId)).thenReturn(Optional.of(deletedPost));
        
//         Post result = postService.deletePost(existingPostId);
        
//         assertNull(result);
//         verify(postRepository).findById(existingPostId);
//         verify(postRepository, never()).save(any(Post.class));
//     }

//     @Test
//     void testLikePostAlreadyDeleted() {
//         Post deletedPost = Post.builder()
//                 .id(existingPostId)
//                 .userProfileId(existingUserId)
//                 .deletedAt(LocalDateTime.now())
//                 .build();
                
//         when(postRepository.findById(existingPostId)).thenReturn(Optional.of(deletedPost));
        
//         Post result = postService.likePost(existingPostId, existingUserId);
        
//         assertNull(result);
//         verify(postRepository).findById(existingPostId);
//         verify(postRepository, never()).save(any(Post.class));
//     }

//     @Test
//     void testConvertToReadPostDtoWithNullUserProfile() {
//         Post postWithoutUser = Post.builder()
//                 .id(existingPostId)
//                 .userProfileId(existingUserId)
//                 .imageUrl("https://example.com/image.jpg")
//                 .caption("Post without user")
//                 .createdAt(LocalDateTime.now())
//                 .userProfile(null)
//                 .likes(null)
//                 .build();
                
//         when(postRepository.findById(existingPostId)).thenReturn(Optional.of(postWithoutUser));
        
//         ReadPostDto result = postService.getPost(existingPostId);
        
//         assertNotNull(result);
//         assertEquals("", result.getUserProfileName());
//         assertEquals(0, result.getLikeCount());
//         assertTrue(result.getLikes().isEmpty());
//     }

//     @Test
//     void testCalculateTimeAgoVariations() {
//         LocalDateTime now = LocalDateTime.now();
        
//         Post minutesPost = Post.builder()
//                 .id(UUID.randomUUID())
//                 .userProfileId(existingUserId)
//                 .caption("Minutes ago")
//                 .createdAt(now.minusMinutes(30))
//                 .userProfile(user)
//                 .likes(new ArrayList<>())
//                 .build();
//         when(postRepository.findById(minutesPost.getId())).thenReturn(Optional.of(minutesPost));
//         ReadPostDto minutesResult = postService.getPost(minutesPost.getId());
//         assertEquals("Just Now", minutesResult.getTimeAgo());
        
//         Post daysPost = Post.builder()
//                 .id(UUID.randomUUID())
//                 .userProfileId(existingUserId)
//                 .caption("Days ago")
//                 .createdAt(now.minusDays(3))
//                 .userProfile(user)
//                 .likes(new ArrayList<>())
//                 .build();
//         when(postRepository.findById(daysPost.getId())).thenReturn(Optional.of(daysPost));
//         ReadPostDto daysResult = postService.getPost(daysPost.getId());
//         assertEquals("1 week ago", daysResult.getTimeAgo());
        
//         Post weeksPost = Post.builder()
//                 .id(UUID.randomUUID())
//                 .userProfileId(existingUserId)
//                 .caption("Weeks ago")
//                 .createdAt(now.minusWeeks(2))
//                 .userProfile(user)
//                 .likes(new ArrayList<>())
//                 .build();
//         when(postRepository.findById(weeksPost.getId())).thenReturn(Optional.of(weeksPost));
//         ReadPostDto weeksResult = postService.getPost(weeksPost.getId());
//         assertEquals("1 month ago", weeksResult.getTimeAgo());
        
//         Post monthsPost = Post.builder()
//                 .id(UUID.randomUUID())
//                 .userProfileId(existingUserId)
//                 .caption("Months ago")
//                 .createdAt(now.minusMonths(6))
//                 .userProfile(user)
//                 .likes(new ArrayList<>())
//                 .build();
//         when(postRepository.findById(monthsPost.getId())).thenReturn(Optional.of(monthsPost));
//         ReadPostDto monthsResult = postService.getPost(monthsPost.getId());
//         assertEquals("1 year ago", monthsResult.getTimeAgo());
        
//         // Test years
//         Post yearsPost = Post.builder()
//                 .id(UUID.randomUUID())
//                 .userProfileId(existingUserId)
//                 .caption("Years ago")
//                 .createdAt(now.minusYears(2))
//                 .userProfile(user)
//                 .likes(new ArrayList<>())
//                 .build();
//         when(postRepository.findById(yearsPost.getId())).thenReturn(Optional.of(yearsPost));
//         ReadPostDto yearsResult = postService.getPost(yearsPost.getId());
//         assertEquals("2 years ago", yearsResult.getTimeAgo());
//     }
// }
