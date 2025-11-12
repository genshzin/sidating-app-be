package io.nasha.sidating_app_be.restcontroller;

import com.fasterxml.jackson.databind.ObjectMapper;
import io.nasha.sidating_app_be.restdto.request.reply.CreateReplyRequestDTO;
import io.nasha.sidating_app_be.restdto.request.reply.DeleteReplyRequestDTO;
import io.nasha.sidating_app_be.restdto.request.reply.UpdateReplyRequestDTO;
import io.nasha.sidating_app_be.restdto.response.reply.ReplyResponseDTO;
import io.nasha.sidating_app_be.restservice.ReplyRestService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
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
class ReplyRestControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private ReplyRestService replyRestService;

    @Autowired
    private ObjectMapper objectMapper;

    private UUID existingReplyId;
    private UUID existingPostId;
    private UUID existingUserId;
    private UUID fakeId;
    private ReplyResponseDTO replyResponseDTO;
    private CreateReplyRequestDTO createReplyRequestDTO;
    private UpdateReplyRequestDTO updateReplyRequestDTO;
    private DeleteReplyRequestDTO deleteReplyRequestDTO;

    @BeforeEach
    void setUp() {
        existingReplyId = UUID.randomUUID();
        existingPostId = UUID.randomUUID();
        existingUserId = UUID.randomUUID();
        fakeId = UUID.randomUUID();

        replyResponseDTO = ReplyResponseDTO.builder()
                .id(existingReplyId)
                .postId(existingPostId)
                .userProfileId(existingUserId)
                .content("Test reply")
                .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .build();

        createReplyRequestDTO = new CreateReplyRequestDTO();
        createReplyRequestDTO.setPostId(existingPostId);
        createReplyRequestDTO.setUserProfileId(existingUserId);
        createReplyRequestDTO.setContent("Test reply");

        updateReplyRequestDTO = new UpdateReplyRequestDTO();
        updateReplyRequestDTO.setId(existingReplyId);
        updateReplyRequestDTO.setUserProfileId(existingUserId);
        updateReplyRequestDTO.setContent("Updated reply");

        deleteReplyRequestDTO = new DeleteReplyRequestDTO();
        deleteReplyRequestDTO.setId(existingReplyId);
        deleteReplyRequestDTO.setUserProfileId(existingUserId);
    }

    @Test
    void testGetAllReplies() throws Exception {
        List<ReplyResponseDTO> replies = List.of(replyResponseDTO);
        when(replyRestService.getAllReplies()).thenReturn(replies);

        mockMvc.perform(get("/api/replies"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value(200))
                .andExpect(jsonPath("$.message").value("Replies retrieved successfully"))
                .andExpect(jsonPath("$.data", hasSize(1)))
                .andExpect(jsonPath("$.data[0].content").value("Test reply"));

        verify(replyRestService).getAllReplies();
    }

    @Test
    void testGetReplyByIdFound() throws Exception {
        when(replyRestService.getReplyById(existingReplyId)).thenReturn(replyResponseDTO);

        mockMvc.perform(get("/api/replies/" + existingReplyId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value(200))
                .andExpect(jsonPath("$.message").value("Reply retrieved successfully"))
                .andExpect(jsonPath("$.data.id").value(existingReplyId.toString()))
                .andExpect(jsonPath("$.data.content").value("Test reply"));

        verify(replyRestService).getReplyById(existingReplyId);
    }

    @Test
    void testGetReplyByIdNotFound() throws Exception {
        when(replyRestService.getReplyById(fakeId)).thenReturn(null);

        mockMvc.perform(get("/api/replies/" + fakeId))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.message").value("Reply with id " + fakeId + " not found"))
                .andExpect(jsonPath("$.data").doesNotExist());

        verify(replyRestService).getReplyById(fakeId);
    }

    @Test
    void testCreateReplySuccess() throws Exception {
        when(replyRestService.createReply(any(CreateReplyRequestDTO.class))).thenReturn(replyResponseDTO);

        mockMvc.perform(post("/api/replies/create")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(createReplyRequestDTO)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.status").value(201))
                .andExpect(jsonPath("$.message").value("Reply created successfully"))
                .andExpect(jsonPath("$.data.content").value("Test reply"));

        verify(replyRestService).createReply(any(CreateReplyRequestDTO.class));
    }

    @Test
    void testCreateReplyValidationError() throws Exception {
        createReplyRequestDTO.setContent("");

        mockMvc.perform(post("/api/replies/create")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(createReplyRequestDTO)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.message").isString());

        verify(replyRestService, never()).createReply(any(CreateReplyRequestDTO.class));
    }

    @Test
    void testUpdateReplySuccess() throws Exception {
        when(replyRestService.updateReply(any(UpdateReplyRequestDTO.class))).thenReturn(replyResponseDTO);

        mockMvc.perform(put("/api/replies/update")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(updateReplyRequestDTO)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value(200))
                .andExpect(jsonPath("$.message").value("Reply updated successfully"))
                .andExpect(jsonPath("$.data.content").value("Test reply"));

        verify(replyRestService).updateReply(any(UpdateReplyRequestDTO.class));
    }

    @Test
    void testUpdateReplyNotFound() throws Exception {
        when(replyRestService.updateReply(any(UpdateReplyRequestDTO.class))).thenThrow(new RuntimeException("Reply with id " + fakeId + " not found"));
        updateReplyRequestDTO.setId(fakeId);

        mockMvc.perform(put("/api/replies/update")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(updateReplyRequestDTO)))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.message").value(containsString("not found")));

        verify(replyRestService).updateReply(any(UpdateReplyRequestDTO.class));
    }

    @Test
    void testUpdateReplyUnauthorized() throws Exception {
        when(replyRestService.updateReply(any(UpdateReplyRequestDTO.class))).thenThrow(new SecurityException("You are not authorized to update this reply"));

        mockMvc.perform(put("/api/replies/update")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(updateReplyRequestDTO)))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.status").value(403))
                .andExpect(jsonPath("$.message").value(containsString("not authorized")));

        verify(replyRestService).updateReply(any(UpdateReplyRequestDTO.class));
    }

    @Test
    void testUpdateReplyValidationError() throws Exception {
        updateReplyRequestDTO.setContent("");

        mockMvc.perform(put("/api/replies/update")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(updateReplyRequestDTO)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.message").isString());

        verify(replyRestService, never()).updateReply(any(UpdateReplyRequestDTO.class));
    }

    @Test
    void testDeleteReplySuccess() throws Exception {
        when(replyRestService.deleteReply(any(DeleteReplyRequestDTO.class))).thenReturn(true);

        mockMvc.perform(delete("/api/replies/delete")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(deleteReplyRequestDTO)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value(200))
                .andExpect(jsonPath("$.message").value("Reply deleted successfully"))
                .andExpect(jsonPath("$.data").value("Reply deleted successfully"));

        verify(replyRestService).deleteReply(any(DeleteReplyRequestDTO.class));
    }

    @Test
    void testDeleteReplyNotFound() throws Exception {
        doThrow(new RuntimeException("Reply with id " + fakeId + " not found")).when(replyRestService).deleteReply(any(DeleteReplyRequestDTO.class));
        deleteReplyRequestDTO.setId(fakeId);

        mockMvc.perform(delete("/api/replies/delete")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(deleteReplyRequestDTO)))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.message").value(containsString("not found")));

        verify(replyRestService).deleteReply(any(DeleteReplyRequestDTO.class));
    }

    @Test
    void testDeleteReplyUnauthorized() throws Exception {
        doThrow(new SecurityException("You are not authorized to delete this reply")).when(replyRestService).deleteReply(any(DeleteReplyRequestDTO.class));

        mockMvc.perform(delete("/api/replies/delete")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(deleteReplyRequestDTO)))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.status").value(403))
                .andExpect(jsonPath("$.message").value(containsString("not authorized")));

        verify(replyRestService).deleteReply(any(DeleteReplyRequestDTO.class));
    }

    @Test
    void testDeleteReplyValidationError() throws Exception {
        deleteReplyRequestDTO.setId(null);

        mockMvc.perform(delete("/api/replies/delete")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(deleteReplyRequestDTO)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.message").isString());

        verify(replyRestService, never()).deleteReply(any(DeleteReplyRequestDTO.class));
    }
}
