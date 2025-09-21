package io.nasha.sidating_app_be.dto.user;

import java.time.LocalDate;
import java.util.UUID;

import org.springframework.format.annotation.DateTimeFormat;

import com.fasterxml.jackson.annotation.JsonFormat;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Past;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class UpdateUserDto {
    @NotNull(message = "ID cannot be null")
    private UUID id;
    
    @NotEmpty(message = "Name cannot be empty")
    @Size(min = 3, max = 50, message = "Name must be between 3 and 50 characters")
    private String name;

    @NotEmpty(message = "Nickname cannot be empty")
    @Size(min = 2, max = 20, message = "Nickname must be between 2 and 20 characters")
    private String nickname;

    @DateTimeFormat(pattern = "yyyy-MM-dd")
    @Past(message = "Birthdate must be in the past")
    private LocalDate birthdate;

    @Size(max = 100, message = "Hobbies cannot exceed 100 characters")
    private String hobbies;

    @Pattern(regexp = "MALE|FEMALE|", message = "Gender must be either MALE or FEMALE")
    private String gender;

    @Size(max = 100, message = "Location cannot exceed 100 characters")
    private String location;

    @Size(max = 500, message = "Bio cannot exceed 500 characters")
    private String bio;

    @NotEmpty(message = "Email cannot be empty")
    @Email(message = "Email should be valid")
    private String email;

    @NotEmpty(message = "Phone number cannot be empty")
    @Pattern(
        regexp = "^\\+?[0-9\\-\\.\\s]{10,20}$",
        message = "Phone number must be 10-20 digits, may include +, -, space, or ."
    )
    private String phoneNumber;

    @Size(max = 100, message = "Interests cannot exceed 100 characters")
    private String interests;

    private boolean isActive;
}
