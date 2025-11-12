package io.nasha.sidating_app_be.restdto.request.reply;

import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.UUID;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class DeleteReplyRequestDTO {
    @NotNull(message = "Reply ID is required")
    private UUID id;

    @NotNull(message = "User Profile ID is required")
    private UUID userProfileId;
}