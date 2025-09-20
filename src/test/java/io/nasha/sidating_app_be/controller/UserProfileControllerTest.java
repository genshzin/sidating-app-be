package io.nasha.sidating_app_be.controller;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.test.web.servlet.MockMvc;

import io.nasha.sidating_app_be.model.UserProfile;
import io.nasha.sidating_app_be.service.UserProfileService;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(UserProfileController.class)
class UserProfileControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private UserProfileService userProfileService;

    private UUID existingId;
    private UUID fakeId = UUID.randomUUID();
    private UserProfile dummyProfile;

    @BeforeEach
    void setUp() {
        existingId = UUID.randomUUID();
        dummyProfile = UserProfile.builder()
            .id(existingId)
            .name("Test User")
            .nickname("Tester")
            .email("test@example.com")
            .phoneNumber("08112233445")
            .birthdate(LocalDate.of(2000, 1, 1))
            .build();

        List<UserProfile> profiles = List.of(dummyProfile);

        when(userProfileService.getAllUserProfile()).thenReturn(profiles);
        when(userProfileService.getUserProfile(existingId)).thenReturn(dummyProfile);
        when(userProfileService.getUserProfile(fakeId)).thenReturn(null);
        when(userProfileService.createUserProfile(any(UserProfile.class))).thenReturn(dummyProfile);
        when(userProfileService.updateUserProfile(any(UserProfile.class))).thenAnswer(invocation -> {
            UserProfile arg = invocation.getArgument(0);
            if (arg.getId() != null && arg.getId().equals(existingId)) {
                return dummyProfile;
            }
            return null;
        });
        when(userProfileService.deleteProfile(existingId)).thenReturn(dummyProfile);
        when(userProfileService.deleteProfile(fakeId)).thenReturn(null);
    }

    @Test
    void testGetAllProfiles() throws Exception {
        mockMvc.perform(get("/profile"))
            .andExpect(status().isOk())
            .andExpect(view().name("profile/view-all"))
            .andExpect(model().attributeExists("userProfiles"));
    }

    @Test
    void testGetProfileById() throws Exception {
        mockMvc.perform(get("/profile/" + existingId))
            .andExpect(status().isOk())
            .andExpect(view().name("profile/detail"))
            .andExpect(model().attributeExists("userProfile"));
    }

    @Test
    void testGetProfileByIdNotFound() throws Exception {
        mockMvc.perform(get("/profile/" + fakeId))
            .andExpect(status().isOk())
            .andExpect(view().name("error/404"))
            .andExpect(model().attributeExists("message"));
    }

    @Test
    void testFormCreateProfile() throws Exception {
        mockMvc.perform(get("/profile/create"))
            .andExpect(status().isOk())
            .andExpect(view().name("profile/form"))
            .andExpect(model().attribute("isEdit", false)) 
            .andExpect(model().attributeExists("userProfile"));
    }

    @Test
    void testCreateProfile() throws Exception {
        mockMvc.perform(post("/profile/create")
            .param("name", "Test User")
            .param("nickname", "Tester")
            .param("email", "test@example.com")
            .param("phoneNumber", "08112233445")
            .param("birthDate", "2000-01-01"))
            .andExpect(status().is3xxRedirection())
            .andExpect(redirectedUrl("/profile"));
    }

    @Test
    void testFormEditProfileFound() throws Exception {
        mockMvc.perform(get("/profile/update/" + existingId))
            .andExpect(status().isOk())
            .andExpect(view().name("profile/form"))
            .andExpect(model().attribute("isEdit", true))  
            .andExpect(model().attributeExists("userProfile"))
            .andExpect(model().attribute("profileId", existingId));
    }

    @Test
    void testFormEditProfileNotFound() throws Exception {
        mockMvc.perform(get("/profile/update/" + fakeId))
            .andExpect(status().isOk())
            .andExpect(view().name("error/404"))
            .andExpect(model().attributeExists("title"))
            .andExpect(model().attributeExists("message"));
    }

    @Test
    void testUpdateProfileFound() throws Exception {
        mockMvc.perform(put("/profile/update/" + existingId)
            .param("name", "Updated User")
            .param("nickname", "UpdatedNick")
            .param("email", "updated@example.com")
            .param("phoneNumber", "08112233445")
            .param("birthDate", "1999-12-31"))
            .andExpect(status().is3xxRedirection())
            .andExpect(redirectedUrl("/profile"));
    }

    @Test
    void testUpdateProfileNotFound() throws Exception {
        mockMvc.perform(put("/profile/update/" + fakeId)
            .param("name", "Test Exist")
            .param("nickname", "None")
            .param("email", "none@example.com")
            .param("phoneNumber", "none")
            .param("birthDate", "1990-01-01"))
            .andExpect(status().is3xxRedirection())
            .andExpect(redirectedUrl("/profile"));
    }

    @Test
    void testDeleteProfileFound() throws Exception {
        mockMvc.perform(delete("/profile/delete/" + existingId))
            .andExpect(status().is3xxRedirection())
            .andExpect(redirectedUrl("/profile"));
    }

    @Test
    void testDeleteProfileNotFound() throws Exception {
        mockMvc.perform(delete("/profile/delete/" + fakeId))
            .andExpect(status().is3xxRedirection())
            .andExpect(redirectedUrl("/profile"));
    }
    
    @Test
    void testMatchPage() throws Exception {
        mockMvc.perform(get("/profile/match"))
            .andExpect(status().isOk())
            .andExpect(view().name("profile/match"))
            .andExpect(model().attributeExists("userProfiles"));
    }
    
    @Test
    void testMatchCalculationSuccess() throws Exception {
        UUID id1 = UUID.randomUUID();
        UUID id2 = UUID.randomUUID();
        UserProfile user1 = UserProfile.builder()
                .id(id1)
                .name("User 1")
                .gender("MALE")
                .build();
        UserProfile user2 = UserProfile.builder()
                .id(id2)
                .name("User 2")
                .gender("FEMALE")
                .build();
                
        when(userProfileService.getUserProfile(id1)).thenReturn(user1);
        when(userProfileService.getUserProfile(id2)).thenReturn(user2);
        when(userProfileService.matchScore(id1, id2)).thenReturn(75);
        
        mockMvc.perform(get("/profile/match")
                .param("user1Id", id1.toString())
                .param("user2Id", id2.toString()))
            .andExpect(status().isOk())
            .andExpect(view().name("profile/match"))
            .andExpect(model().attributeExists("matchScore"))
            .andExpect(model().attributeExists("matchMessage"))
            .andExpect(model().attributeExists("matchImage"));
    }
    
    @Test
    void testMatchSameUser() throws Exception {
        UUID id = UUID.randomUUID();
        UserProfile user = UserProfile.builder()
                .id(id)
                .name("Same User")
                .gender("MALE")
                .build();
                
        when(userProfileService.getUserProfile(id)).thenReturn(user);
        
        mockMvc.perform(get("/profile/match")
                .param("user1Id", id.toString())
                .param("user2Id", id.toString()))
            .andExpect(status().isOk())
            .andExpect(view().name("profile/match"))
            .andExpect(model().attribute("error", "Cannot match the same user with themselves"));
    }
    
    @Test
    void testMatchUserNotFound() throws Exception {
        UUID id1 = UUID.randomUUID();
        UUID id2 = UUID.randomUUID();
                
        when(userProfileService.getUserProfile(id1)).thenReturn(null);
        when(userProfileService.getUserProfile(id2)).thenReturn(null);
        
        mockMvc.perform(get("/profile/match")
                .param("user1Id", id1.toString())
                .param("user2Id", id2.toString()))
            .andExpect(status().isOk())
            .andExpect(view().name("profile/match"))
            .andExpect(model().attribute("error", "One or both users not found"));
    }
    
    @Test
    void testMatchWithLowScore() throws Exception {
        UUID id1 = UUID.randomUUID();
        UUID id2 = UUID.randomUUID();
        UserProfile user1 = UserProfile.builder()
                .id(id1)
                .name("User 1")
                .gender("MALE")
                .build();
        UserProfile user2 = UserProfile.builder()
                .id(id2)
                .name("User 2")
                .gender("MALE") 
                .build();
                
        when(userProfileService.getUserProfile(id1)).thenReturn(user1);
        when(userProfileService.getUserProfile(id2)).thenReturn(user2);
        when(userProfileService.matchScore(id1, id2)).thenReturn(25); 
        
        mockMvc.perform(get("/profile/match")
                .param("user1Id", id1.toString())
                .param("user2Id", id2.toString()))
            .andExpect(status().isOk())
            .andExpect(view().name("profile/match"))
            .andExpect(model().attribute("matchMessage", "Sebatas Teman"))
            .andExpect(model().attribute("matchScore", 25));
    }
    
    @Test
    void testMatchWithMediumScore() throws Exception {
        UUID id1 = UUID.randomUUID();
        UUID id2 = UUID.randomUUID();
        UserProfile user1 = UserProfile.builder()
                .id(id1)
                .name("User 1")
                .gender("MALE")
                .build();
        UserProfile user2 = UserProfile.builder()
                .id(id2)
                .name("User 2")
                .gender("FEMALE") 
                .build();
                
        when(userProfileService.getUserProfile(id1)).thenReturn(user1);
        when(userProfileService.getUserProfile(id2)).thenReturn(user2);
        when(userProfileService.matchScore(id1, id2)).thenReturn(65); 
        
        mockMvc.perform(get("/profile/match")
                .param("user1Id", id1.toString())
                .param("user2Id", id2.toString()))
            .andExpect(status().isOk())
            .andExpect(view().name("profile/match"))
            .andExpect(model().attribute("matchMessage", "Teman Sejati"))
            .andExpect(model().attribute("matchScore", 65));
    }
    
    @Test
    void testMatchWithHighScore() throws Exception {
        UUID id1 = UUID.randomUUID();
        UUID id2 = UUID.randomUUID();
        UserProfile user1 = UserProfile.builder()
                .id(id1)
                .name("User 1")
                .gender("MALE")
                .build();
        UserProfile user2 = UserProfile.builder()
                .id(id2)
                .name("User 2")
                .gender("FEMALE") 
                .build();
                
        when(userProfileService.getUserProfile(id1)).thenReturn(user1);
        when(userProfileService.getUserProfile(id2)).thenReturn(user2);
        when(userProfileService.matchScore(id1, id2)).thenReturn(85); 
        
        mockMvc.perform(get("/profile/match")
                .param("user1Id", id1.toString())
                .param("user2Id", id2.toString()))
            .andExpect(status().isOk())
            .andExpect(view().name("profile/match"))
            .andExpect(model().attribute("matchMessage", "Cocok"))
            .andExpect(model().attribute("matchScore", 85));
    }
    
    @Test
    void testMatchWithVeryHighScore() throws Exception {
        UUID id1 = UUID.randomUUID();
        UUID id2 = UUID.randomUUID();
        UserProfile user1 = UserProfile.builder()
                .id(id1)
                .name("User 1")
                .gender("MALE")
                .build();
        UserProfile user2 = UserProfile.builder()
                .id(id2)
                .name("User 2")
                .gender("FEMALE") 
                .build();
                
        when(userProfileService.getUserProfile(id1)).thenReturn(user1);
        when(userProfileService.getUserProfile(id2)).thenReturn(user2);
        when(userProfileService.matchScore(id1, id2)).thenReturn(95); 
        
        mockMvc.perform(get("/profile/match")
                .param("user1Id", id1.toString())
                .param("user2Id", id2.toString()))
            .andExpect(status().isOk())
            .andExpect(view().name("profile/match"))
            .andExpect(model().attribute("matchMessage", "Cinta Abadi"))
            .andExpect(model().attribute("matchScore", 95));
    }
}