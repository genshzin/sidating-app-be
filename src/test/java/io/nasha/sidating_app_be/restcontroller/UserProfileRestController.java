package io.nasha.sidating_app_be.restcontroller;

import io.nasha.sidating_app_be.restdto.request.userprofile.AddUserProfileRequestDTO;
import io.nasha.sidating_app_be.restdto.request.userprofile.UpdateUserProfileRequestDTO;
import io.nasha.sidating_app_be.restdto.response.userprofile.UserProfileResponseDTO;
import io.nasha.sidating_app_be.restservice.UserProfileRestService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

import static org.hamcrest.Matchers.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc(addFilters = false)
class UserProfileRestControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private UserProfileRestService userProfileRestService;

    @Autowired
    private ObjectMapper objectMapper;

    private UUID existingUserId;
    private UUID fakeUserId;
    private UserProfileResponseDTO userProfileResponseDTO;
    private AddUserProfileRequestDTO addUserProfileRequestDTO;
    private UpdateUserProfileRequestDTO updateUserProfileRequestDTO;

    @BeforeEach
    void setUp() {
        existingUserId = UUID.randomUUID();
        fakeUserId = UUID.randomUUID();

        userProfileResponseDTO = UserProfileResponseDTO.builder()
                .id(existingUserId)
                .name("Muhammad Hafiz")
                .nickname("hafiz")
                .birthdate(LocalDate.of(2004, 8, 10))
                .age(19)
                .ageGroup("18-25")
                .hobbies("coding, reading")
                .gender("MALE")
                .location("Jakarta, Indonesia")
                .bio("Information System Student.")
                .email("hafiz@example.com")
                .phoneNumber("08123456789")
                .interests("Technology, Startups, AI")
                .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .isActive(true)
                .build();

        addUserProfileRequestDTO = new AddUserProfileRequestDTO();
        addUserProfileRequestDTO.setName("Muhammad Hafiz");
        addUserProfileRequestDTO.setNickname("hafiz");
        addUserProfileRequestDTO.setBirthdate(LocalDate.of(2004, 8, 10));
        addUserProfileRequestDTO.setHobbies(List.of("coding", "reading"));
        addUserProfileRequestDTO.setGender("MALE");
        addUserProfileRequestDTO.setLocation("Jakarta, Indonesia");
        addUserProfileRequestDTO.setBio("Information System Student.");
        addUserProfileRequestDTO.setEmail("hafiz@example.com");
        addUserProfileRequestDTO.setPhoneNumber("08123456789");
        addUserProfileRequestDTO.setInterests(List.of("Technology", "Startups", "AI"));
        addUserProfileRequestDTO.setActive(true);
        addUserProfileRequestDTO.setUsername("newuser");
        addUserProfileRequestDTO.setPassword("secret123");

        updateUserProfileRequestDTO = new UpdateUserProfileRequestDTO();
        updateUserProfileRequestDTO.setId(existingUserId);
        updateUserProfileRequestDTO.setName("Muhammad Hafiz Updated");
        updateUserProfileRequestDTO.setNickname("hafiz_updated");
        updateUserProfileRequestDTO.setBirthdate(LocalDate.of(2004, 8, 10));
        updateUserProfileRequestDTO.setHobbies(List.of("coding", "gaming"));
        updateUserProfileRequestDTO.setGender("MALE");
        updateUserProfileRequestDTO.setLocation("Bogor, Indonesia");
        updateUserProfileRequestDTO.setBio("Updated bio.");
        updateUserProfileRequestDTO.setEmail("hafiz_updated@example.com");
        updateUserProfileRequestDTO.setPhoneNumber("08123456780");
        updateUserProfileRequestDTO.setInterests(List.of("Technology", "Gaming"));
        updateUserProfileRequestDTO.setActive(false);
    }

    @Test
    void testGetAllProfiles() throws Exception {
        List<UserProfileResponseDTO> profiles = List.of(userProfileResponseDTO);
        when(userProfileRestService.getAllUserProfile()).thenReturn(profiles);

        mockMvc.perform(get("/api/profile"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value(200))
                .andExpect(jsonPath("$.message").value("Data User Profile Berhasil Ditemukan"))
                .andExpect(jsonPath("$.data", hasSize(1)))
                .andExpect(jsonPath("$.data[0].name").value("Muhammad Hafiz"));

        verify(userProfileRestService).getAllUserProfile();
    }

    @Test
    void testGetAllProfilesWithSearch() throws Exception {
        List<UserProfileResponseDTO> profiles = List.of(userProfileResponseDTO);
        when(userProfileRestService.searchUserProfilesByName("hafiz")).thenReturn(profiles);

        mockMvc.perform(get("/api/profile").param("search", "hafiz"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value(200))
                .andExpect(jsonPath("$.data", hasSize(1)))
                .andExpect(jsonPath("$.data[0].name").value("Muhammad Hafiz"));

        verify(userProfileRestService).searchUserProfilesByName("hafiz");
    }

    @Test
    void testGetUserProfileFound() throws Exception {
        when(userProfileRestService.getUserProfile(existingUserId)).thenReturn(userProfileResponseDTO);

        mockMvc.perform(get("/api/profile/" + existingUserId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value(200))
                .andExpect(jsonPath("$.message").value("Data User Profile Berhasil Ditemukan"))
                .andExpect(jsonPath("$.data.name").value("Muhammad Hafiz"))
                .andExpect(jsonPath("$.data.id").value(existingUserId.toString()));

        verify(userProfileRestService).getUserProfile(existingUserId);
    }

    @Test
    void testGetUserProfileNotFound() throws Exception {
        when(userProfileRestService.getUserProfile(fakeUserId)).thenReturn(null);

        mockMvc.perform(get("/api/profile/" + fakeUserId))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.message").value("User Profile Tidak Ditemukan"))
                .andExpect(jsonPath("$.data").doesNotExist());

        verify(userProfileRestService).getUserProfile(fakeUserId);
    }

    @Test
    void testCreateUserProfileSuccess() throws Exception {
        when(userProfileRestService.createUserProfile(any(AddUserProfileRequestDTO.class)))
                .thenReturn(userProfileResponseDTO);

        mockMvc.perform(post("/api/profile/create")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(addUserProfileRequestDTO)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.status").value(201))
                .andExpect(jsonPath("$.message").value("Data User Profile Berhasil Dibuat"))
                .andExpect(jsonPath("$.data.name").value("Muhammad Hafiz"));

        verify(userProfileRestService).createUserProfile(any(AddUserProfileRequestDTO.class));
    }

    @Test
    void testCreateUserProfileFail() throws Exception {
        when(userProfileRestService.createUserProfile(any(AddUserProfileRequestDTO.class)))
                .thenReturn(null);

        mockMvc.perform(post("/api/profile/create")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(addUserProfileRequestDTO)))
                .andExpect(status().isInternalServerError())
                .andExpect(jsonPath("$.status").value(500))
                .andExpect(jsonPath("$.message").value("Username sudah digunakan. Silakan pilih username lain."));

        verify(userProfileRestService).createUserProfile(any(AddUserProfileRequestDTO.class));
    }

    @Test
    void testCreateUserProfileValidationError() throws Exception {
        addUserProfileRequestDTO.setName("");
        addUserProfileRequestDTO.setEmail("invalid-email");

        mockMvc.perform(post("/api/profile/create")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(addUserProfileRequestDTO)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.message").isString());

        verify(userProfileRestService, never()).createUserProfile(any(AddUserProfileRequestDTO.class));
    }

    @Test
    void testUpdateUserProfileSuccess() throws Exception {
        when(userProfileRestService.updateUserProfile(any(UpdateUserProfileRequestDTO.class)))
                .thenReturn(userProfileResponseDTO);

        mockMvc.perform(put("/api/profile/update")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(updateUserProfileRequestDTO)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value(200))
                .andExpect(jsonPath("$.message").value("Data User Profile Berhasil Diupdate"))
                .andExpect(jsonPath("$.data.name").value("Muhammad Hafiz"));

        verify(userProfileRestService).updateUserProfile(any(UpdateUserProfileRequestDTO.class));
    }

    @Test
    void testUpdateUserProfileNotFound() throws Exception {
        when(userProfileRestService.updateUserProfile(any(UpdateUserProfileRequestDTO.class)))
                .thenReturn(null);

        mockMvc.perform(put("/api/profile/update")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(updateUserProfileRequestDTO)))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.message").value("User Profile Tidak Ditemukan"));

        verify(userProfileRestService).updateUserProfile(any(UpdateUserProfileRequestDTO.class));
    }

    @Test
    void testUpdateUserProfileValidationError() throws Exception {
        updateUserProfileRequestDTO.setName("");
        updateUserProfileRequestDTO.setEmail("invalid-email");

        mockMvc.perform(put("/api/profile/update")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(updateUserProfileRequestDTO)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400));

        verify(userProfileRestService, never()).updateUserProfile(any(UpdateUserProfileRequestDTO.class));
    }

    @Test
    void testUpdateUserProfileServerError() throws Exception {
        when(userProfileRestService.updateUserProfile(any(UpdateUserProfileRequestDTO.class)))
                .thenThrow(new RuntimeException("Database error"));

        mockMvc.perform(put("/api/profile/update")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(updateUserProfileRequestDTO)))
                .andExpect(status().isInternalServerError())
                .andExpect(jsonPath("$.status").value(500))
                .andExpect(jsonPath("$.message", containsString("Terjadi kesalahan pada server")));

        verify(userProfileRestService).updateUserProfile(any(UpdateUserProfileRequestDTO.class));
    }

    @Test
    void testDeleteUserProfileSuccess() throws Exception {
        when(userProfileRestService.deleteUserProfile(existingUserId))
                .thenReturn(userProfileResponseDTO);

        mockMvc.perform(delete("/api/profile/delete/" + existingUserId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value(200))
                .andExpect(jsonPath("$.message").value("Data User Profile Berhasil Dihapus"))
                .andExpect(jsonPath("$.data.name").value("Muhammad Hafiz"));

        verify(userProfileRestService).deleteUserProfile(existingUserId);
    }

    @Test
    void testDeleteUserProfileNotFound() throws Exception {
        when(userProfileRestService.deleteUserProfile(fakeUserId))
                .thenReturn(null);

        mockMvc.perform(delete("/api/profile/delete/" + fakeUserId))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.message").value("User Profile Tidak Ditemukan"));

        verify(userProfileRestService).deleteUserProfile(fakeUserId);
    }

    @Test
    void testDeleteUserProfileServerError() throws Exception {
        when(userProfileRestService.deleteUserProfile(existingUserId))
                .thenThrow(new RuntimeException("Database error"));

        mockMvc.perform(delete("/api/profile/delete/" + existingUserId))
                .andExpect(status().isInternalServerError())
                .andExpect(jsonPath("$.status").value(500))
                .andExpect(jsonPath("$.message", containsString("Terjadi kesalahan pada server")));

        verify(userProfileRestService).deleteUserProfile(existingUserId);
    }
}
