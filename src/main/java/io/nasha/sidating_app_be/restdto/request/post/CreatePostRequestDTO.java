package io.nasha.sidating_app_be.restdto.request.post;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;


@Data
@NoArgsConstructor
@AllArgsConstructor
public class CreatePostRequestDTO {
    @NotBlank(message = "ImageUrl is required")
    private String imageUrl;

    @NotBlank(message = "Caption is required")
    private String caption;
}
