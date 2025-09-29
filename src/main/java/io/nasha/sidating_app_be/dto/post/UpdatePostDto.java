package io.nasha.sidating_app_be.dto.post;

import java.util.UUID;

import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UpdatePostDto {
    @NotNull(message = "Post ID is required")
    private UUID id;
    
    @NotNull(message = "User profile ID is required")
    private UUID userProfileId;
    
    @NotEmpty(message = "Image URL is required")
    @Pattern(regexp = "^(http|https)://.*", message = "Image URL must start with http:// or https://")
    private String imageUrl;
    
    @Size(max = 500, message = "Caption cannot be longer than 500 characters")
    private String caption;
}
