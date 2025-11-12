package io.nasha.sidating_app_be.restdto.request.reply;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.UUID;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class UpdateReplyRequestDTO {
    @NotNull(message = "Reply ID is required")
    private UUID id;

    @NotBlank(message = "Content is required")
    private String content;

    @NotNull(message = "User Profile ID is required")
    private UUID userProfileId;
}