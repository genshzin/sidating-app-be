// package io.nasha.sidating_app_be.controller;

// import org.junit.jupiter.api.BeforeEach;
// import org.junit.jupiter.api.Test;
// import org.springframework.beans.factory.annotation.Autowired;
// import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
// import org.springframework.boot.test.context.SpringBootTest;
// import org.springframework.boot.test.mock.mockito.MockBean;
// import org.springframework.http.MediaType;
// import org.springframework.test.web.servlet.MockMvc;

// import io.nasha.sidating_app_be.dto.user.CreateUserDto;
// import io.nasha.sidating_app_be.dto.user.ReadUserProfileDto;
// import io.nasha.sidating_app_be.dto.user.UpdateUserDto;
// import io.nasha.sidating_app_be.model.UserProfile;
// // import io.nasha.sidating_app_be.service.UserProfileService;

// import java.time.LocalDate;
// import java.util.List;
// import java.util.UUID;

// import static org.junit.jupiter.api.Assertions.assertEquals;
// import static org.junit.jupiter.api.Assertions.assertNotNull;
// import static org.junit.jupiter.api.Assertions.assertTrue;
// import static org.mockito.ArgumentMatchers.any;
// import static org.mockito.Mockito.when;
// import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
// import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

// @SpringBootTest
// @AutoConfigureMockMvc
// class UserProfileControllerTest {

//     @Autowired
//     private MockMvc mockMvc;

//     @MockBean
//     private UserProfileService userProfileService;

//     private UUID existingId;
//     private UserProfile dummyProfile;
//     private UUID fakeId = UUID.randomUUID();

//     @BeforeEach
//     void setUp() {
//         CreateUserDto createUserDto = CreateUserDto.builder()
//             .name("Test User")
//             .nickname("Tester")
//             .email("test@example.com")
//             .phoneNumber("08112233445")
//             .birthdate(LocalDate.of(2000, 1, 1))
//             .build();
        
//         this.existingId = UUID.randomUUID();
//         this.dummyProfile = UserProfile.builder()
//             .id(existingId)
//             .name(createUserDto.getName())
//             .nickname(createUserDto.getNickname())
//             .email(createUserDto.getEmail())
//             .phoneNumber(createUserDto.getPhoneNumber())
//             .birthdate(createUserDto.getBirthdate())
//             .build();
            
//         // List<ReadUserProfileDto> profileDtos = List.of(
//         //     ReadUserProfileDto.builder()
//         //         .id(existingId)
//         //         .name("Test User")
//         //         .nickname("Tester")
//         //         .build()
//         // );
            
//         List<UserProfile> profiles = List.of(dummyProfile);
//         when(userProfileService.createUserProfile(any(CreateUserDto.class))).thenReturn(dummyProfile);
//         when(userProfileService.getAllUserProfile()).thenReturn(profiles);
//         when(userProfileService.getUserProfile(existingId)).thenReturn(dummyProfile);
//         when(userProfileService.getUserProfile(fakeId)).thenReturn(null);
//         when(userProfileService.updateUserProfile(any(UpdateUserDto.class))).thenReturn(dummyProfile);
//         when(userProfileService.deleteProfile(existingId)).thenReturn(dummyProfile);
//         when(userProfileService.deleteProfile(fakeId)).thenReturn(null);
//     }

//     @Test
//     void testGetAllProfiles() throws Exception {
//         mockMvc.perform(get("/profile"))
//             .andExpect(status().isOk())
//             .andExpect(view().name("profile/view-all"))
//             .andExpect(model().attributeExists("userProfiles"));
//     }

//     @Test
//     void testGetProfileById() throws Exception {
//         mockMvc.perform(get("/profile/" + existingId))
//             .andExpect(status().isOk())
//             .andExpect(view().name("profile/detail"))
//             .andExpect(model().attributeExists("userProfile"));
//     }

//     @Test
//     void testGetProfileByIdNotFound() throws Exception {
//         mockMvc.perform(get("/profile/" + fakeId))
//             .andExpect(status().isOk())
//             .andExpect(view().name("error/404"))
//             .andExpect(model().attributeExists("message"));
//     }

//     @Test
//     void testFormCreateProfile() throws Exception {
//         mockMvc.perform(get("/profile/create"))
//             .andExpect(status().isOk())
//             .andExpect(view().name("profile/form"))
//             .andExpect(model().attribute("isEdit", false)) 
//             .andExpect(model().attributeExists("userProfile"));
//     }

//     @Test
//     void testCreateProfile() throws Exception {
//         mockMvc.perform(post("/profile/create")
//             .param("name", "Test User")
//             .param("nickname", "Tester")
//             .param("email", "test@example.com")
//             .param("phoneNumber", "08112233445")
//             .param("birthDate", "2000-01-01"))
//             .andExpect(status().is3xxRedirection())
//             .andExpect(redirectedUrl("/profile"));
//     }

//     @Test
//     void testFormEditProfileFound() throws Exception {
//         mockMvc.perform(get("/profile/update/" + existingId))
//             .andExpect(status().isOk())
//             .andExpect(view().name("profile/form"))
//             .andExpect(model().attribute("isEdit", true))  
//             .andExpect(model().attributeExists("userProfile"))
//             .andExpect(model().attribute("profileId", existingId));
//     }

//     @Test
//     void testFormEditProfileNotFound() throws Exception {
//         mockMvc.perform(get("/profile/update/" + fakeId))
//             .andExpect(status().isOk())
//             .andExpect(view().name("error/404"))
//             .andExpect(model().attributeExists("title"))
//             .andExpect(model().attributeExists("message"));
//     }

//     @Test
//     void testUpdateProfileFound() throws Exception {
//         mockMvc.perform(post("/profile/update/" + existingId)
//             .param("_method", "put")
//             .contentType(MediaType.APPLICATION_FORM_URLENCODED)
//             .param("name", "Updated User")
//             .param("nickname", "UpdatedNick")
//             .param("email", "updated@example.com")
//             .param("phoneNumber", "08112233445")
//             .param("birthDate", "1999-12-31"))
//             .andExpect(status().is3xxRedirection())
//             .andExpect(redirectedUrl("/profile"));
//     }

//     @Test
//     void testUpdateProfileNotFound() throws Exception {
//         when(userProfileService.updateUserProfile(any(UpdateUserDto.class))).thenReturn(null);
        
//         mockMvc.perform(post("/profile/update/" + fakeId)
//             .param("_method", "put")
//             .contentType(MediaType.APPLICATION_FORM_URLENCODED)
//             .param("name", "Test Exist")
//             .param("nickname", "None")
//             .param("email", "none@example.com")
//             .param("phoneNumber", "08112233445") 
//             .param("birthDate", "1990-01-01"))
//             .andExpect(status().is3xxRedirection())
//             .andExpect(redirectedUrl("/profile"));
//     }

//     @Test
//     void testDeleteProfileFound() throws Exception {
//         mockMvc.perform(post("/profile/delete/" + existingId)
//             .param("_method", "delete"))
//             .andExpect(status().is3xxRedirection())
//             .andExpect(redirectedUrl("/profile"));
//     }

//     @Test
//     void testDeleteProfileNotFound() throws Exception {
//         mockMvc.perform(post("/profile/delete/" + fakeId)
//             .param("_method", "delete"))
//             .andExpect(status().is3xxRedirection())
//             .andExpect(redirectedUrl("/profile"));
//     }
    
//     @Test
//     void testMatchPage() throws Exception {
//         mockMvc.perform(get("/profile/match"))
//             .andExpect(status().isOk())
//             .andExpect(view().name("profile/match"))
//             .andExpect(model().attributeExists("userProfiles"));
//     }
    
//     @Test
//     void testGetRandomMatchScoreAndMessage() {
//         UserProfile user1 = UserProfile.builder()
//             .id(UUID.randomUUID())
//             .name("Test User 1")
//             .nickname("Tester1")
//             .email("test1@example.com")
//             .phoneNumber("08112233445")
//             .birthdate(LocalDate.of(2000, 1, 1))
//             .build();
        
//         UserProfile user2 = UserProfile.builder()
//             .id(UUID.randomUUID())
//             .name("Test User 2")
//             .nickname("Tester2")
//             .email("test2@example.com")
//             .phoneNumber("08112233446")
//             .birthdate(LocalDate.of(2000, 2, 2))
//             .build();
        
//         when(userProfileService.getRandomMatchScore(user1.getId(), user2.getId())).thenReturn(75);
//         when(userProfileService.getRandomMatchScore(null, user2.getId())).thenReturn(0);
//         when(userProfileService.getRandomMatchScore(user1.getId(), null)).thenReturn(0);
//         when(userProfileService.getRandomMatchScore(user1.getId(), user1.getId())).thenReturn(0);
//         when(userProfileService.getMatchMessage(75)).thenReturn("Teman Sejati");
        
//         int score = userProfileService.getRandomMatchScore(user1.getId(), user2.getId());
        
//         assertTrue(score >= 0 && score <= 100);
//         String msg = userProfileService.getMatchMessage(score);
//         assertNotNull(msg);
//         assertEquals(0, userProfileService.getRandomMatchScore(null, user2.getId()));
//         assertEquals(0, userProfileService.getRandomMatchScore(user1.getId(), null));
//         assertEquals(0, userProfileService.getRandomMatchScore(user1.getId(), user1.getId()));
//     }

//     @Test
//     void testGetMatchMessage() {
//         when(userProfileService.getMatchMessage(10)).thenReturn("Sebatas Teman");
//         when(userProfileService.getMatchMessage(65)).thenReturn("Teman Sejati");
//         when(userProfileService.getMatchMessage(85)).thenReturn("Cocok");
//         when(userProfileService.getMatchMessage(95)).thenReturn("Cinta Abadi");
        
//         assertEquals("Sebatas Teman", userProfileService.getMatchMessage(10));
//         assertEquals("Teman Sejati", userProfileService.getMatchMessage(65));
//         assertEquals("Cocok", userProfileService.getMatchMessage(85));
//         assertEquals("Cinta Abadi", userProfileService.getMatchMessage(95));
//     }

//     @Test
//     void testGetMatchImage() {
//         when(userProfileService.getMatchImage(10)).thenReturn("https://image.idntimes.com/post/20250707/1000267415_0946f347-af1f-4e17-99fd-ac4c6d8f0b33.jpg");
//         when(userProfileService.getMatchImage(65)).thenReturn("https://pbs.twimg.com/media/FddMGmGVIAA1TZK.jpg");
//         when(userProfileService.getMatchImage(85)).thenReturn("https://i.pinimg.com/736x/ce/a8/9f/cea89fdbabc6429cc0cf192245ad75a5.jpg");
//         when(userProfileService.getMatchImage(95)).thenReturn("https://png.pngtree.com/background/20220714/original/pngtree-romantic-love-design-with-pink-picture-image_1606181.jpg");
        
//         assertEquals("https://image.idntimes.com/post/20250707/1000267415_0946f347-af1f-4e17-99fd-ac4c6d8f0b33.jpg",
//                 userProfileService.getMatchImage(10));
//         assertEquals("https://pbs.twimg.com/media/FddMGmGVIAA1TZK.jpg", userProfileService.getMatchImage(65));
//         assertEquals("https://i.pinimg.com/736x/ce/a8/9f/cea89fdbabc6429cc0cf192245ad75a5.jpg",
//                 userProfileService.getMatchImage(85));
//         assertEquals(
//                 "https://png.pngtree.com/background/20220714/original/pngtree-romantic-love-design-with-pink-picture-image_1606181.jpg",
//                 userProfileService.getMatchImage(95));
//     }

//     @Test
//     void testCreateProfileWithValidationErrors() throws Exception {
//         mockMvc.perform(post("/profile/create")
//             .param("name", "")
//             .param("nickname", "")
//             .param("email", "invalid-email")
//             .param("phoneNumber", "")
//             .param("birthDate", ""))
//             .andExpect(status().isOk())
//             .andExpect(view().name("profile/form"))
//             .andExpect(model().attribute("isEdit", false));
//     }

//     @Test
//     void testUpdateProfileWithValidationErrors() throws Exception {
//         mockMvc.perform(post("/profile/update/" + existingId)
//             .param("_method", "put")
//             .param("name", "") 
//             .param("nickname", "")
//             .param("email", "invalid-email")
//             .param("phoneNumber", "")
//             .param("birthDate", ""))
//             .andExpect(status().isOk())
//             .andExpect(view().name("profile/form"))
//             .andExpect(model().attribute("isEdit", true))
//             .andExpect(model().attribute("profileId", existingId));
//     }

//     @Test
//     void testMatchPageWithSameUser() throws Exception {
//         mockMvc.perform(get("/profile/match")
//             .param("user1Id", existingId.toString())
//             .param("user2Id", existingId.toString()))
//             .andExpect(status().isOk())
//             .andExpect(view().name("profile/match"))
//             .andExpect(model().attributeExists("error"))
//             .andExpect(model().attribute("error", "Cannot match the same user with themselves"));
//     }

//     @Test
//     void testMatchPageWithInvalidUsers() throws Exception {
//         UUID invalidId = UUID.randomUUID();
//         mockMvc.perform(get("/profile/match")
//             .param("user1Id", invalidId.toString())
//             .param("user2Id", existingId.toString()))
//             .andExpect(status().isOk())
//             .andExpect(view().name("profile/match"))
//             .andExpect(model().attributeExists("error"))
//             .andExpect(model().attribute("error", "One or both users not found"));
//     }

//     @Test
//     void testMatchPageWithValidUsers() throws Exception {
//         UUID secondUserId = UUID.randomUUID();
//         UserProfile secondUser = UserProfile.builder()
//             .id(secondUserId)
//             .name("Second User")
//             .build();
            
//         when(userProfileService.getUserProfile(secondUserId)).thenReturn(secondUser);
//         when(userProfileService.getRandomMatchScore(existingId, secondUserId)).thenReturn(75);
//         when(userProfileService.getMatchMessage(75)).thenReturn("Teman Sejati");
//         when(userProfileService.getMatchImage(75)).thenReturn("https://example.com/image.jpg");
        
//         mockMvc.perform(get("/profile/match")
//             .param("user1Id", existingId.toString())
//             .param("user2Id", secondUserId.toString()))
//             .andExpect(status().isOk())
//             .andExpect(view().name("profile/match"))
//             .andExpect(model().attributeExists("user1"))
//             .andExpect(model().attributeExists("user2"))
//             .andExpect(model().attributeExists("matchScore"))
//             .andExpect(model().attributeExists("matchMessage"))
//             .andExpect(model().attributeExists("matchImage"));
//     }

//     @Test
//     void testSearchProfilesWithResults() throws Exception {
//         List<ReadUserProfileDto> searchResults = List.of(
//             ReadUserProfileDto.builder()
//                 .id(existingId)
//                 .name("Test User")
//                 .build()
//         );
        
//         when(userProfileService.searchUsersByName("Test")).thenReturn(searchResults);
        
//         mockMvc.perform(get("/profile/search")
//             .param("name", "Test"))
//             .andExpect(status().isOk())
//             .andExpect(view().name("profile/view-all"))
//             .andExpect(model().attributeExists("userProfiles"))
//             .andExpect(model().attribute("userProfiles", searchResults));
//     }

// }