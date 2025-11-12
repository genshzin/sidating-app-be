package io.nasha.sidating_app_be.restservice;

import io.nasha.sidating_app_be.model.Reply;
import io.nasha.sidating_app_be.repository.ReplyRepository;
import io.nasha.sidating_app_be.restdto.external.PostDTO;
import io.nasha.sidating_app_be.restdto.external.UserProfileDTO;
import io.nasha.sidating_app_be.restdto.request.reply.CreateReplyRequestDTO;
import io.nasha.sidating_app_be.restdto.request.reply.DeleteReplyRequestDTO;
import io.nasha.sidating_app_be.restdto.request.reply.UpdateReplyRequestDTO;
import io.nasha.sidating_app_be.restdto.response.reply.ReplyResponseDTO;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
public class ReplyRestService {

    @Autowired
    private ReplyRepository replyRepository;

    @Autowired
    private ExternalApiService externalApiService;


    public List<ReplyResponseDTO> getAllReplies() {
        List<Reply> replies = replyRepository.findAll();
        return replies.stream()
                .map(this::mapToResponseDTO)
                .collect(Collectors.toList());
    }

    public List<ReplyResponseDTO> getRepliesByPostId(UUID postId) {
        List<Reply> replies = replyRepository.findByPostIdOrderByCreatedAtDesc(postId);
        return replies.stream()
                .map(this::mapToResponseDTO)
                .collect(Collectors.toList());
    }

    public ReplyResponseDTO getReplyById(UUID id) {
        Reply reply = replyRepository.findById(id).orElse(null);
        if (reply == null) {
            return null;
        }
        return mapToResponseDTO(reply);
    }

    public ReplyResponseDTO createReply(CreateReplyRequestDTO requestDTO) {
        PostDTO post = externalApiService.getPost(requestDTO.getPostId());
        if (post == null) {
            throw new RuntimeException("Post with id " + requestDTO.getPostId() + " not found");
        }

        UserProfileDTO user = externalApiService.getUserProfile(requestDTO.getUserProfileId());
        if (user == null) {
            System.err.println("Warning: User profile not found for userId: " + requestDTO.getUserProfileId() +
                             ". Creating reply anyway.");
        }

        Reply reply = Reply.builder()
                .postId(requestDTO.getPostId())
                .userProfileId(requestDTO.getUserProfileId())
                .content(requestDTO.getContent())
                .build();

        Reply savedReply = replyRepository.save(reply);
        return mapToResponseDTO(savedReply);
    }

    public ReplyResponseDTO updateReply(UpdateReplyRequestDTO requestDTO) {
        Reply reply = replyRepository.findById(requestDTO.getId()).orElse(null);
        if (reply == null) {
            throw new RuntimeException("Reply with id " + requestDTO.getId() + " not found");
        }

        if (!reply.getUserProfileId().equals(requestDTO.getUserProfileId())) {
            throw new SecurityException("You are not authorized to update this reply");
        }

        reply.setContent(requestDTO.getContent());
        
        Reply savedReply = replyRepository.save(reply);
        return mapToResponseDTO(savedReply);
    }

    public boolean deleteReply(DeleteReplyRequestDTO requestDTO) {
        Reply reply = replyRepository.findById(requestDTO.getId()).orElse(null);
        if (reply == null) {
            throw new RuntimeException("Reply with id " + requestDTO.getId() + " not found");
        }

        // Check if the user is authorized to delete this reply
        if (!reply.getUserProfileId().equals(requestDTO.getUserProfileId())) {
            throw new SecurityException("You are not authorized to delete this reply");
        }

        replyRepository.delete(reply);
        return true;
    }



    private ReplyResponseDTO mapToResponseDTO(Reply reply) {
        
        UserProfileDTO user = externalApiService.getUserProfile(reply.getUserProfileId());
        PostDTO post = externalApiService.getPost(reply.getPostId());

        return ReplyResponseDTO.builder()
                .id(reply.getId())
                .postId(reply.getPostId())
                .userProfileId(reply.getUserProfileId())
                .content(reply.getContent())
                .createdAt(reply.getCreatedAt())
                .updatedAt(reply.getUpdatedAt())
                .userProfile(user)
                .post(post)
                .build();
    }
}
