package io.nasha.sidating_app_be.restservice;

import io.nasha.sidating_app_be.model.Reply;
import io.nasha.sidating_app_be.repository.ReplyRepository;
import io.nasha.sidating_app_be.restdto.external.PostDTO;
import io.nasha.sidating_app_be.restdto.external.UserProfileDTO;
import io.nasha.sidating_app_be.restdto.request.reply.CreateReplyRequestDTO;
import io.nasha.sidating_app_be.restdto.request.reply.DeleteReplyRequestDTO;
import io.nasha.sidating_app_be.restdto.request.reply.UpdateReplyRequestDTO;
import io.nasha.sidating_app_be.restdto.response.reply.ReplyResponseDTO;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.*;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ReplyRestServiceTest {

    @Mock
    private ReplyRepository replyRepository;

    @Mock
    private ExternalApiService externalApiService;

    @InjectMocks
    private ReplyRestService replyRestService;

    private UUID replyId;
    private UUID postId;
    private UUID userId;
    private Reply reply;
    private PostDTO postDTO;
    private UserProfileDTO userProfileDTO;
    private CreateReplyRequestDTO createReplyRequestDTO;
    private UpdateReplyRequestDTO updateReplyRequestDTO;
    private DeleteReplyRequestDTO deleteReplyRequestDTO;

    @BeforeEach
    void setUp() {
        replyId = UUID.randomUUID();
        postId = UUID.randomUUID();
        userId = UUID.randomUUID();

        reply = Reply.builder()
                .id(replyId)
                .postId(postId)
                .userProfileId(userId)
                .content("Test reply")
                .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .build();

        postDTO = PostDTO.builder().id(postId).build();
        userProfileDTO = UserProfileDTO.builder().id(userId).build();

        createReplyRequestDTO = new CreateReplyRequestDTO();
        createReplyRequestDTO.setPostId(postId);
        createReplyRequestDTO.setUserProfileId(userId);
        createReplyRequestDTO.setContent("Test reply");

        updateReplyRequestDTO = new UpdateReplyRequestDTO();
        updateReplyRequestDTO.setId(replyId);
        updateReplyRequestDTO.setUserProfileId(userId);
        updateReplyRequestDTO.setContent("Updated reply");

        deleteReplyRequestDTO = new DeleteReplyRequestDTO();
        deleteReplyRequestDTO.setId(replyId);
        deleteReplyRequestDTO.setUserProfileId(userId);
    }

    @Test
    void testGetAllReplies() {
        when(replyRepository.findAll()).thenReturn(List.of(reply));
        when(externalApiService.getUserProfile(userId)).thenReturn(userProfileDTO);
        when(externalApiService.getPost(postId)).thenReturn(postDTO);

        List<ReplyResponseDTO> result = replyRestService.getAllReplies();

        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals("Test reply", result.get(0).getContent());
        verify(replyRepository).findAll();
    }

    @Test
    void testGetRepliesByPostId() {
        when(replyRepository.findByPostIdOrderByCreatedAtDesc(postId)).thenReturn(List.of(reply));
        when(externalApiService.getUserProfile(userId)).thenReturn(userProfileDTO);
        when(externalApiService.getPost(postId)).thenReturn(postDTO);

        List<ReplyResponseDTO> result = replyRestService.getRepliesByPostId(postId);

        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals(postId, result.get(0).getPostId());
        verify(replyRepository).findByPostIdOrderByCreatedAtDesc(postId);
    }

    @Test
    void testGetReplyByIdFound() {
        when(replyRepository.findById(replyId)).thenReturn(Optional.of(reply));
        when(externalApiService.getUserProfile(userId)).thenReturn(userProfileDTO);
        when(externalApiService.getPost(postId)).thenReturn(postDTO);

        ReplyResponseDTO result = replyRestService.getReplyById(replyId);

        assertNotNull(result);
        assertEquals(replyId, result.getId());
        assertEquals("Test reply", result.getContent());
        verify(replyRepository).findById(replyId);
    }

    @Test
    void testGetReplyByIdNotFound() {
        when(replyRepository.findById(replyId)).thenReturn(Optional.empty());

        ReplyResponseDTO result = replyRestService.getReplyById(replyId);

        assertNull(result);
        verify(replyRepository).findById(replyId);
    }

    @Test
    void testCreateReplySuccess() {
        when(externalApiService.getPost(postId)).thenReturn(postDTO);
        when(externalApiService.getUserProfile(userId)).thenReturn(userProfileDTO);
        when(replyRepository.save(any(Reply.class))).thenReturn(reply);

        ReplyResponseDTO result = replyRestService.createReply(createReplyRequestDTO);

        assertNotNull(result);
        assertEquals("Test reply", result.getContent());
        verify(replyRepository).save(any(Reply.class));
    }

    @Test
    void testCreateReplyPostNotFound() {
        when(externalApiService.getPost(postId)).thenReturn(null);

        RuntimeException ex = assertThrows(RuntimeException.class, () -> replyRestService.createReply(createReplyRequestDTO));
        assertTrue(ex.getMessage().contains("not found"));
    }

    @Test
    void testUpdateReplySuccess() {
        when(replyRepository.findById(replyId)).thenReturn(Optional.of(reply));
        when(replyRepository.save(any(Reply.class))).thenAnswer(invocation -> {
            Reply arg = invocation.getArgument(0);
            reply.setContent(arg.getContent());
            return reply;
        });
        when(externalApiService.getUserProfile(userId)).thenReturn(userProfileDTO);
        when(externalApiService.getPost(postId)).thenReturn(postDTO);

        ReplyResponseDTO result = replyRestService.updateReply(updateReplyRequestDTO);

        assertNotNull(result);
        assertEquals("Updated reply", result.getContent());
        verify(replyRepository).save(any(Reply.class));
    }

    @Test
    void testUpdateReplyNotFound() {
        when(replyRepository.findById(replyId)).thenReturn(Optional.empty());

        RuntimeException ex = assertThrows(RuntimeException.class, () -> replyRestService.updateReply(updateReplyRequestDTO));
        assertTrue(ex.getMessage().contains("not found"));
    }

    @Test
    void testUpdateReplyUnauthorized() {
        Reply otherReply = Reply.builder().id(replyId).postId(postId).userProfileId(UUID.randomUUID()).content("Other").build();
        when(replyRepository.findById(replyId)).thenReturn(Optional.of(otherReply));

        SecurityException ex = assertThrows(SecurityException.class, () -> replyRestService.updateReply(updateReplyRequestDTO));
        assertTrue(ex.getMessage().contains("not authorized"));
    }

    @Test
    void testDeleteReplySuccess() {
        when(replyRepository.findById(replyId)).thenReturn(Optional.of(reply));
        doNothing().when(replyRepository).delete(reply);

        boolean result = replyRestService.deleteReply(deleteReplyRequestDTO);

        assertTrue(result);
        verify(replyRepository).delete(reply);
    }

    @Test
    void testDeleteReplyNotFound() {
        when(replyRepository.findById(replyId)).thenReturn(Optional.empty());

        RuntimeException ex = assertThrows(RuntimeException.class, () -> replyRestService.deleteReply(deleteReplyRequestDTO));
        assertTrue(ex.getMessage().contains("not found"));
    }

    @Test
    void testDeleteReplyUnauthorized() {
        Reply otherReply = Reply.builder().id(replyId).postId(postId).userProfileId(UUID.randomUUID()).content("Other").build();
        when(replyRepository.findById(replyId)).thenReturn(Optional.of(otherReply));

        SecurityException ex = assertThrows(SecurityException.class, () -> replyRestService.deleteReply(deleteReplyRequestDTO));
        assertTrue(ex.getMessage().contains("not authorized"));
    }
}
