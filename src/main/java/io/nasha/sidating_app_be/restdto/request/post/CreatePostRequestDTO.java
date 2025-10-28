package io.nasha.sidating_app_be.restdto.request.post;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

import java.util.UUID;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class CreatePostRequestDTO {
    @NotNull(message = "UserProfileId is required")
    private UUID userProfileId;

    @NotBlank(message = "ImageUrl is required")
    private String imageUrl;

    @NotBlank(message = "Caption is required")
    private String caption;
}
