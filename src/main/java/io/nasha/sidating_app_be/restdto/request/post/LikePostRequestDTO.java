package io.nasha.sidating_app_be.restdto.request.post;

import jakarta.validation.constraints.NotNull;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

import java.util.UUID;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class LikePostRequestDTO {
    @NotNull(message = "Post ID is required")
    private UUID id;

    @NotNull(message = "User Profile ID is required")
    private UUID userProfileId;
}
