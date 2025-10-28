package io.nasha.sidating_app_be.restservice;

import io.nasha.sidating_app_be.model.Post;
import io.nasha.sidating_app_be.model.UserProfile;
import io.nasha.sidating_app_be.repository.PostRepository;
import io.nasha.sidating_app_be.repository.UserProfileRepository;
import io.nasha.sidating_app_be.restdto.request.post.CreatePostRequestDTO;
import io.nasha.sidating_app_be.restdto.request.post.DeletePostRequestDTO;
import io.nasha.sidating_app_be.restdto.request.post.LikePostRequestDTO;
import io.nasha.sidating_app_be.restdto.request.post.UpdatePostRequestDTO;
import io.nasha.sidating_app_be.restdto.response.post.PostResponseDTO;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class PostRestServiceTest {

    @Mock
    private PostRepository postRepository;

    @Mock
    private UserProfileRepository userProfileRepository;

    @InjectMocks
    private PostRestServiceImpl postRestService;

    private UUID existingUserId;
    private UUID fakeUserId;
    private UUID existingPostId;
    private Post post;
    private UserProfile user;
    private CreatePostRequestDTO createPostRequestDTO;
    private UpdatePostRequestDTO updatePostRequestDTO;
    private DeletePostRequestDTO deletePostRequestDTO;
    private LikePostRequestDTO likePostRequestDTO;

    @BeforeEach
    void setUp() {
        existingUserId = UUID.randomUUID();
        fakeUserId = UUID.randomUUID();
        existingPostId = UUID.randomUUID();

        user = UserProfile.builder()
                .id(existingUserId)
                .name("Muhammad Hafiz")
                .nickname("hafiz")
                .birthdate(LocalDate.of(2004, 8, 10))
                .build();

        post = Post.builder()
                .id(existingPostId)
                .userProfileId(existingUserId)
                .imageUrl("https://example.com/image.jpg")
                .caption("Test post")
                .createdAt(LocalDateTime.now())
                .userProfile(user)
                .likes(new ArrayList<>())
                .build();

        createPostRequestDTO = new CreatePostRequestDTO();
        createPostRequestDTO.setUserProfileId(existingUserId);
        createPostRequestDTO.setImageUrl("https://example.com/image.jpg");
        createPostRequestDTO.setCaption("Test post");

        updatePostRequestDTO = new UpdatePostRequestDTO();
        updatePostRequestDTO.setId(existingPostId);
        updatePostRequestDTO.setImageUrl("https://example.com/updated-image.jpg");
        updatePostRequestDTO.setCaption("Updated post");

        deletePostRequestDTO = new DeletePostRequestDTO();
        deletePostRequestDTO.setId(existingPostId);

        likePostRequestDTO = new LikePostRequestDTO();
        likePostRequestDTO.setId(existingPostId);
        likePostRequestDTO.setUserProfileId(existingUserId);
    }

    @Test
    void testGetAllPosts() {
        List<Post> posts = List.of(post);
        when(postRepository.findAll()).thenReturn(posts);

        List<PostResponseDTO> result = postRestService.getAllPosts();

        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals("Test post", result.get(0).getCaption());
        assertEquals("Muhammad Hafiz", result.get(0).getUserProfileName());
        
        verify(postRepository).findAll();
    }

    @Test
    void testGetPostByUserId() {
        List<Post> posts = List.of(post);
        when(postRepository.findByUserProfileId(existingUserId)).thenReturn(posts);

        List<PostResponseDTO> result = postRestService.getPostByUserId(existingUserId);

        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals(existingUserId, result.get(0).getUserProfileId());
        
        verify(postRepository).findByUserProfileId(existingUserId);
    }

    @Test
    void testGetPostByDate() {
        String dateString = "2024-01-01";
        LocalDateTime startOfDay = LocalDate.parse(dateString).atStartOfDay();
        LocalDateTime endOfDay = LocalDate.parse(dateString).atTime(23, 59, 59, 999_999_999);
        
        List<Post> posts = List.of(post);
        when(postRepository.findByCreatedAtBetween(startOfDay, endOfDay)).thenReturn(posts);

        List<PostResponseDTO> result = postRestService.getPostByDate(dateString);

        assertNotNull(result);
        assertEquals(1, result.size());
        
        verify(postRepository).findByCreatedAtBetween(startOfDay, endOfDay);
    }

    @Test
    void testGetPostByUserIdAndDate() {
        String dateString = "2024-01-01";
        LocalDateTime startOfDay = LocalDate.parse(dateString).atStartOfDay();
        LocalDateTime endOfDay = LocalDate.parse(dateString).atTime(23, 59, 59, 999_999_999);
        
        List<Post> posts = List.of(post);
        when(postRepository.findByUserProfileIdAndCreatedAtBetween(existingUserId, startOfDay, endOfDay))
                .thenReturn(posts);

        List<PostResponseDTO> result = postRestService.getPostByUserIdAndDate(existingUserId, dateString);

        assertNotNull(result);
        assertEquals(1, result.size());
        
        verify(postRepository).findByUserProfileIdAndCreatedAtBetween(existingUserId, startOfDay, endOfDay);
    }

    @Test
    void testGetPostById() {
        when(postRepository.findById(existingPostId)).thenReturn(Optional.of(post));

        PostResponseDTO result = postRestService.getPostById(existingPostId);

        assertNotNull(result);
        assertEquals(existingPostId, result.getId());
        assertEquals("Test post", result.getCaption());
        
        verify(postRepository).findById(existingPostId);
    }

    @Test
    void testGetPostByIdNotFound() {
        when(postRepository.findById(fakeUserId)).thenReturn(Optional.empty());

        PostResponseDTO result = postRestService.getPostById(fakeUserId);

        assertNull(result);
        verify(postRepository).findById(fakeUserId);
    }

    @Test
    void testCreatePost() {
        when(userProfileRepository.findById(existingUserId)).thenReturn(Optional.of(user));
        when(postRepository.save(any(Post.class))).thenReturn(post);

        PostResponseDTO result = postRestService.createPost(createPostRequestDTO);

        assertNotNull(result);
        assertEquals("Test post", result.getCaption());
        assertEquals("Muhammad Hafiz", result.getUserProfileName());
        
        verify(userProfileRepository).findById(existingUserId);
        verify(postRepository).save(any(Post.class));
    }

    @Test
    void testCreatePostUserNotFound() {
        createPostRequestDTO.setUserProfileId(fakeUserId);
        when(userProfileRepository.findById(fakeUserId)).thenReturn(Optional.empty());

        PostResponseDTO result = postRestService.createPost(createPostRequestDTO);

        assertNull(result);
        verify(userProfileRepository).findById(fakeUserId);
        verify(postRepository, never()).save(any(Post.class));
    }

    @Test
    void testUpdatePost() {
        when(postRepository.findById(existingPostId)).thenReturn(Optional.of(post));
        when(postRepository.save(any(Post.class))).thenReturn(post);

        PostResponseDTO result = postRestService.updatePost(updatePostRequestDTO);

        assertNotNull(result);
        verify(postRepository).findById(existingPostId);
        verify(postRepository).save(any(Post.class));
    }

    @Test
    void testUpdatePostNotFound() {
        updatePostRequestDTO.setId(fakeUserId);
        when(postRepository.findById(fakeUserId)).thenReturn(Optional.empty());

        PostResponseDTO result = postRestService.updatePost(updatePostRequestDTO);

        assertNull(result);
        verify(postRepository).findById(fakeUserId);
        verify(postRepository, never()).save(any(Post.class));
    }

    @Test
    void testUpdatePostWithNullValues() {
        updatePostRequestDTO.setImageUrl(null);
        updatePostRequestDTO.setCaption(null);
        
        when(postRepository.findById(existingPostId)).thenReturn(Optional.of(post));
        when(postRepository.save(any(Post.class))).thenReturn(post);

        PostResponseDTO result = postRestService.updatePost(updatePostRequestDTO);

        assertNotNull(result);
        verify(postRepository).save(any(Post.class));
    }

    @Test
    void testDeletePost() {
        when(postRepository.findById(existingPostId)).thenReturn(Optional.of(post));

        boolean result = postRestService.deletePost(deletePostRequestDTO);

        assertTrue(result);
        verify(postRepository).findById(existingPostId);
        verify(postRepository).delete(post);
    }

    @Test
    void testDeletePostNotFound() {
        deletePostRequestDTO.setId(fakeUserId);
        when(postRepository.findById(fakeUserId)).thenReturn(Optional.empty());

        boolean result = postRestService.deletePost(deletePostRequestDTO);

        assertFalse(result);
        verify(postRepository).findById(fakeUserId);
        verify(postRepository, never()).delete(any(Post.class));
    }

    @Test
    void testLikePost() {
        when(postRepository.findById(existingPostId)).thenReturn(Optional.of(post));
        when(userProfileRepository.findById(existingUserId)).thenReturn(Optional.of(user));
        when(postRepository.save(any(Post.class))).thenReturn(post);

        boolean result = postRestService.likePost(likePostRequestDTO);

        assertTrue(result);
        verify(postRepository).findById(existingPostId);
        verify(userProfileRepository).findById(existingUserId);
        verify(postRepository).save(post);
    }

    @Test
    void testLikePostAlreadyLiked() {
        post.getLikes().add(user);
        when(postRepository.findById(existingPostId)).thenReturn(Optional.of(post));
        when(userProfileRepository.findById(existingUserId)).thenReturn(Optional.of(user));

        boolean result = postRestService.likePost(likePostRequestDTO);

        assertTrue(result);
        verify(postRepository).findById(existingPostId);
        verify(userProfileRepository).findById(existingUserId);
        verify(postRepository, never()).save(any(Post.class));
    }

    @Test
    void testLikePostNotFound() {
        likePostRequestDTO.setId(fakeUserId);
        when(postRepository.findById(fakeUserId)).thenReturn(Optional.empty());

        boolean result = postRestService.likePost(likePostRequestDTO);

        assertFalse(result);
        verify(postRepository).findById(fakeUserId);
        verify(userProfileRepository, never()).findById(any(UUID.class));
    }

    @Test
    void testLikePostUserNotFound() {
        likePostRequestDTO.setUserProfileId(fakeUserId);
        when(postRepository.findById(existingPostId)).thenReturn(Optional.of(post));
        when(userProfileRepository.findById(fakeUserId)).thenReturn(Optional.empty());

        boolean result = postRestService.likePost(likePostRequestDTO);

        assertFalse(result);
        verify(postRepository).findById(existingPostId);
        verify(userProfileRepository).findById(fakeUserId);
        verify(postRepository, never()).save(any(Post.class));
    }

    @Test
    void testMapToPostResponseDTOWithNullUserProfile() {
        post.setUserProfile(null);
        when(postRepository.findById(existingPostId)).thenReturn(Optional.of(post));

        PostResponseDTO result = postRestService.getPostById(existingPostId);

        assertNotNull(result);
        assertEquals("Unknown User", result.getUserProfileName());
    }

    @Test
    void testTimeAgoCalculation() {
        LocalDateTime now = LocalDateTime.now();
        
        // Test hours ago
        post.setCreatedAt(now.minusHours(5));
        when(postRepository.findById(existingPostId)).thenReturn(Optional.of(post));
        PostResponseDTO hoursResult = postRestService.getPostById(existingPostId);
        assertTrue(hoursResult.getTimeAgo().contains("hour"));
        
        // Test days ago
        post.setCreatedAt(now.minusDays(3));
        when(postRepository.findById(existingPostId)).thenReturn(Optional.of(post));
        PostResponseDTO daysResult = postRestService.getPostById(existingPostId);
        assertTrue(daysResult.getTimeAgo().contains("day"));
        
        // Test weeks ago
        post.setCreatedAt(now.minusWeeks(2));
        when(postRepository.findById(existingPostId)).thenReturn(Optional.of(post));
        PostResponseDTO weeksResult = postRestService.getPostById(existingPostId);
        assertTrue(weeksResult.getTimeAgo().contains("week"));
    }

    @Test
    void testLikeCountCalculation() {
        UserProfile anotherUser = UserProfile.builder()
                .id(UUID.randomUUID())
                .nickname("another")
                .build();
        
        post.getLikes().add(user);
        post.getLikes().add(anotherUser);
        
        when(postRepository.findById(existingPostId)).thenReturn(Optional.of(post));

        PostResponseDTO result = postRestService.getPostById(existingPostId);

        assertEquals(2, result.getLikeCount());
        assertEquals(2, result.getLikes().size());
        assertTrue(result.getLikes().contains("hafiz"));
        assertTrue(result.getLikes().contains("another"));
    }
}
