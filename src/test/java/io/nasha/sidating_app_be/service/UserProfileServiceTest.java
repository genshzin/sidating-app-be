// package io.nasha.sidating_app_be.service;

// import io.nasha.sidating_app_be.dto.user.CreateUserDto;
// import io.nasha.sidating_app_be.dto.user.UpdateUserDto;
// import io.nasha.sidating_app_be.model.UserProfile;
// import io.nasha.sidating_app_be.repository.UserProfileRepository;

// // import org.h2.command.ddl.CreateUser;
// // import org.h2.command.dml.Update;
// import org.junit.jupiter.api.BeforeEach;
// import org.junit.jupiter.api.Test;
// import org.junit.jupiter.api.extension.ExtendWith;
// import org.mockito.InjectMocks;
// import org.mockito.Mock;
// import org.mockito.junit.jupiter.MockitoExtension;

// import java.time.LocalDate;
// import java.util.List;
// import java.util.Optional;
// // import java.util.Random;
// import java.util.UUID;

// import static org.junit.jupiter.api.Assertions.*;
// import static org.mockito.Mockito.*;

// @ExtendWith(MockitoExtension.class)
// class UserProfileServiceTest {

//     @Mock
//     private UserProfileRepository userProfileRepository;
    
//     @InjectMocks
//     private UserProfileServiceImpl service;

//     private UserProfile user1, user2;
//     private UUID user1Id, user2Id;
//     @BeforeEach
//     void setup() {
//         user1Id = UUID.randomUUID();
//         user2Id = UUID.randomUUID();
//         user1 = UserProfile.builder()
//                 .id(user1Id)
//                 .name("A")
//                 .gender("MALE")
//                 .birthdate(LocalDate.of(2000, 1, 1))
//                 .build();
//         user2 = UserProfile.builder()
//                 .id(user2Id)
//                 .name("B")
//                 .gender("FEMALE")
//                 .birthdate(LocalDate.of(2001, 2, 2))
//                 .build();
//     }
    
//     @Test
//     void testCreateAndGetUserProfile() {
//         when(userProfileRepository.save(any(UserProfile.class))).thenReturn(user1);
//         CreateUserDto dto = CreateUserDto.builder()
//                 .name("A")
//                 .gender("MALE")
//                 .birthdate(LocalDate.of(2000, 1, 1))
//                 .build();

//         UserProfile createdUser = service.createUserProfile(dto);

//         assertNotNull(createdUser);
//         assertEquals(user1.getName(), createdUser.getName());
//         assertEquals(user1.getGender(), createdUser.getGender());

//         verify(userProfileRepository, times(1)).save(any(UserProfile.class));
//     }
    
//     @Test
//     void testUpdateUserProfile() {
//         UUID userId = UUID.randomUUID();
//         UserProfile userProfile = UserProfile.builder()
//                 .id(userId)
//                 .name("A")
//                 .gender("MALE")
//                 .birthdate(LocalDate.of(2000, 1, 1))
//                 .build();
//         UpdateUserDto updateDto = UpdateUserDto.builder()
//                 .id(userId)
//                 .name("Updated")
//                 .gender("MALE")
//                 .birthdate(LocalDate.of(2000, 1, 1))
//                 .build();
//         when(userProfileRepository.findById(userId)).thenReturn(Optional.of(userProfile));
//         when(userProfileRepository.save(any(UserProfile.class))).thenAnswer(invocation -> invocation.getArgument(0));
//         UserProfile updatedUser = service.updateUserProfile(updateDto);
//         assertNotNull(updatedUser);
//         assertEquals("Updated", updatedUser.getName());

//         verify(userProfileRepository, times(1)).findById(userId);
//         verify(userProfileRepository, times(1)).save(any(UserProfile.class));
//     }
    
//     @Test
//     void testDeleteUserProfile() {
//         when(userProfileRepository.findById(user1Id)).thenReturn(Optional.of(user1));
//         when(userProfileRepository.save(any(UserProfile.class))).thenAnswer(invocation -> invocation.getArgument(0));
//         UserProfile deletedProfile = service.deleteProfile(user1Id);
//         verify(userProfileRepository, times(1)).save(any(UserProfile.class));
//         assertNotNull(deletedProfile);

//         when(userProfileRepository.findById(user1Id)).thenReturn(Optional.empty());
//         assertNull(service.getUserProfile(user1Id));

//         when(userProfileRepository.findById(any())).thenReturn(Optional.empty());
//         assertNull(service.deleteProfile(UUID.randomUUID()));
//         assertNull(service.deleteProfile(null));

//     }
    
//     @Test
//     void testGetRandomMatchScoreAndMessage() {
//         when(userProfileRepository.findById(user1Id)).thenReturn(Optional.of(user1));
//         when(userProfileRepository.findById(user2Id)).thenReturn(Optional.of(user2));
        
//         int score = service.getRandomMatchScore(user1Id, user2Id);
//         assertTrue(score >= 50 && score <= 100);
//         String msg = service.getMatchMessage(score);
//         assertNotNull(msg);
        
//         assertEquals(0, service.getRandomMatchScore(null, user2Id));
//         assertEquals(0, service.getRandomMatchScore(user1Id, null));
//         assertEquals(0, service.getRandomMatchScore(user1Id, user1Id));
//     }
    
    
//     @Test
//     void testGetUserProfileNotFound() {
//         when(userProfileRepository.findById(any(UUID.class))).thenReturn(Optional.empty());
        
//         UserProfile result = service.getUserProfile(UUID.randomUUID());
        
//         assertNull(result);
//     }

//     @Test
//     void testUpdateUserProfileNotFound() {
//         UpdateUserDto updateDto = UpdateUserDto.builder()
//                 .id(UUID.randomUUID())
//                 .name("Not Found")
//                 .build();
                
//         when(userProfileRepository.findById(any(UUID.class))).thenReturn(Optional.empty());
        
//         UserProfile result = service.updateUserProfile(updateDto);
        
//         assertNull(result);
//     }

//     @Test
//     void testSearchUsersByName() {
//         when(userProfileRepository.findByNameContainingIgnoreCase("A")).thenReturn(List.of(user1));
//         when(userProfileRepository.findAll()).thenReturn(List.of(user1, user2));
        
//         var result1 = service.searchUsersByName("A");
//         var result2 = service.searchUsersByName("");
//         var result3 = service.searchUsersByName(null);
        
//         assertEquals(1, result1.size());
//         assertEquals(2, result2.size());
//         assertEquals(2, result3.size());
        
//         verify(userProfileRepository).findByNameContainingIgnoreCase("A");
//         verify(userProfileRepository, times(2)).findAll();
//     }

//     @Test
//     void testGetAllUserProfileDto() {
//         when(userProfileRepository.findAll()).thenReturn(List.of(user1, user2));
        
//         var result = service.getAllUserProfileDto();
        
//         assertEquals(2, result.size());
//         verify(userProfileRepository).findAll();
//     }

//     @Test
//     void testGetAllUserProfile() {
//         when(userProfileRepository.findAll()).thenReturn(List.of(user1, user2));
        
//         var result = service.getAllUserProfile();
        
//         assertEquals(2, result.size());
//         verify(userProfileRepository).findAll();
//     }

//     @Test
//     void testGetMatchMessage() {
//         assertEquals("Sebatas Teman", service.getMatchMessage(30));
//         assertEquals("Teman Sejati", service.getMatchMessage(60));
//         assertEquals("Cocok", service.getMatchMessage(80));
//         assertEquals("Cinta Abadi", service.getMatchMessage(95));
//     }

//     @Test
//     void testGetMatchImage() {
//         String result1 = service.getMatchImage(30);
//         String result2 = service.getMatchImage(60);
//         String result3 = service.getMatchImage(80);
//         String result4 = service.getMatchImage(95);
        
//         assertNotNull(result1);
//         assertNotNull(result2);
//         assertNotNull(result3);
//         assertNotNull(result4);
//         assertTrue(result1.contains("http"));
//         assertTrue(result2.contains("http"));
//         assertTrue(result3.contains("http"));
//         assertTrue(result4.contains("http"));
//     }

//     @Test
//     void testConvertToReadUserProfileDto() {
//         when(userProfileRepository.findAll()).thenReturn(List.of(user1));
        
//         var result = service.getAllUserProfileDto();
        
//         assertEquals(1, result.size());
//         assertEquals(user1.getName(), result.get(0).getName());
//         assertEquals(user1.getId(), result.get(0).getId());
//     }

// }
