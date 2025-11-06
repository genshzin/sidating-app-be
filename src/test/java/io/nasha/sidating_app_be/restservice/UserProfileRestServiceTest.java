package io.nasha.sidating_app_be.restservice;

import io.nasha.sidating_app_be.model.UserProfile;
import io.nasha.sidating_app_be.model.Role;
import io.nasha.sidating_app_be.repository.UserProfileRepository;
import io.nasha.sidating_app_be.repository.RoleRepository;
import io.nasha.sidating_app_be.restdto.request.userprofile.AddUserProfileRequestDTO;
import io.nasha.sidating_app_be.restdto.request.userprofile.UpdateUserProfileRequestDTO;
import io.nasha.sidating_app_be.restdto.response.userprofile.UserProfileResponseDTO;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import io.nasha.sidating_app_be.security.jwt.JwtUtils;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class UserProfileRestServiceTest {

    @Mock
    private UserProfileRepository userProfileRepository;

    @Mock
    private RoleRepository roleRepository;

    @Mock
    private JwtUtils jwtUtils;

    @InjectMocks
    private UserProfileRestServiceImpl userProfileRestService;

    private UUID existingUserId;
    private UUID fakeUserId;
    private UserProfile userProfile;
    private AddUserProfileRequestDTO addUserProfileRequestDTO;
    private UpdateUserProfileRequestDTO updateUserProfileRequestDTO;
    private UserProfile adminUser;
    private Role adminRole;

    @BeforeEach
    void setUp() {
        existingUserId = UUID.randomUUID();
        fakeUserId = UUID.randomUUID();

        userProfile = UserProfile.builder()
                .id(existingUserId)
                .name("Muhammad Hafiz")
                .nickname("hafiz")
                .birthdate(LocalDate.of(2004, 8, 10))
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
                .username("owner")
                .build();

        adminRole = new Role();
        adminRole.setRoleName("Admin");
        adminUser = new UserProfile();
        adminUser.setId(UUID.randomUUID());
        adminUser.setUsername("admin");
        adminUser.setRole(adminRole);

        addUserProfileRequestDTO = new AddUserProfileRequestDTO();
        addUserProfileRequestDTO.setUsername("newuser");
        addUserProfileRequestDTO.setPassword("secret123");
        addUserProfileRequestDTO.setRoleName("User");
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
    void testCreateUserProfile() {
        when(userProfileRepository.findByUsername("newuser")).thenReturn(null);
        Role userRole = new Role(); userRole.setRoleName("User");
        when(roleRepository.findByRoleName("User")).thenReturn(java.util.Optional.of(userRole));
        when(userProfileRepository.save(any(UserProfile.class))).thenReturn(userProfile);

        UserProfileResponseDTO result = userProfileRestService.createUserProfile(addUserProfileRequestDTO);

        assertNotNull(result);
        assertEquals("Muhammad Hafiz", result.getName());
        assertEquals("hafiz", result.getNickname());
        assertEquals("MALE", result.getGender());
        assertEquals(21, result.getAge()); // Based on birthdate 2004-8-10
        assertEquals("18-25", result.getAgeGroup());
        
        verify(userProfileRepository).save(any(UserProfile.class));
    }

    @Test
    void testGetAllUserProfile() {
        when(jwtUtils.getCurrentUsername()).thenReturn("admin");
        when(userProfileRepository.findByUsername("admin")).thenReturn(adminUser);
        List<UserProfile> userProfiles = List.of(userProfile);
        when(userProfileRepository.findAll()).thenReturn(userProfiles);

        List<UserProfileResponseDTO> result = userProfileRestService.getAllUserProfile();

        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals("Muhammad Hafiz", result.get(0).getName());
        
        verify(userProfileRepository).findAll();
    }

    @Test
    void testGetAllUserProfileExcludeDeleted() {
        when(jwtUtils.getCurrentUsername()).thenReturn("admin");
        when(userProfileRepository.findByUsername("admin")).thenReturn(adminUser);
        UserProfile deletedUser = UserProfile.builder()
                .id(UUID.randomUUID())
                .name("Deleted User")
                .deletedAt(LocalDateTime.now())
                .build();
        
        List<UserProfile> userProfiles = List.of(userProfile, deletedUser);
        when(userProfileRepository.findAll()).thenReturn(userProfiles);

        List<UserProfileResponseDTO> result = userProfileRestService.getAllUserProfile();

        assertEquals(1, result.size());
        assertEquals("Muhammad Hafiz", result.get(0).getName());
        
        verify(userProfileRepository).findAll();
    }

    @Test
    void testSearchUserProfilesByName() {
        List<UserProfile> userProfiles = List.of(userProfile);
        when(userProfileRepository.findByNameContainingIgnoreCase("hafiz")).thenReturn(userProfiles);

        List<UserProfileResponseDTO> result = userProfileRestService.searchUserProfilesByName("hafiz");

        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals("Muhammad Hafiz", result.get(0).getName());
        
        verify(userProfileRepository).findByNameContainingIgnoreCase("hafiz");
    }

    @Test
    void testSearchUserProfilesByNameEmpty() {
        List<UserProfile> userProfiles = List.of(userProfile);
        when(userProfileRepository.findAll()).thenReturn(userProfiles);

        List<UserProfileResponseDTO> result = userProfileRestService.searchUserProfilesByName("");

        assertNotNull(result);
        assertEquals(1, result.size());
        
        verify(userProfileRepository).findAll();
    }

    @Test
    void testGetUserProfile() {
        when(jwtUtils.getCurrentUsername()).thenReturn("admin");
        when(userProfileRepository.findByUsername("admin")).thenReturn(adminUser);
        when(userProfileRepository.findById(existingUserId)).thenReturn(Optional.of(userProfile));

        UserProfileResponseDTO result = userProfileRestService.getUserProfile(existingUserId);

        assertNotNull(result);
        assertEquals("Muhammad Hafiz", result.getName());
        assertEquals(existingUserId, result.getId());
        
        verify(userProfileRepository).findById(existingUserId);
    }

    @Test
    void testGetUserProfileNotFound() {
        when(userProfileRepository.findById(fakeUserId)).thenReturn(Optional.empty());

        UserProfileResponseDTO result = userProfileRestService.getUserProfile(fakeUserId);

        assertNull(result);
        verify(userProfileRepository).findById(fakeUserId);
    }

    @Test
    void testUpdateUserProfile() {
        when(jwtUtils.getCurrentUsername()).thenReturn("owner");
        when(userProfileRepository.findByUsername("owner")).thenReturn(userProfile);
        when(userProfileRepository.findById(existingUserId)).thenReturn(Optional.of(userProfile));
        when(userProfileRepository.save(any(UserProfile.class))).thenReturn(userProfile);

        UserProfileResponseDTO result = userProfileRestService.updateUserProfile(updateUserProfileRequestDTO);

        assertNotNull(result);
        verify(userProfileRepository).findById(existingUserId);
        verify(userProfileRepository).save(any(UserProfile.class));
    }

    @Test
    void testUpdateUserProfileNotFound() {
        updateUserProfileRequestDTO.setId(fakeUserId);
        when(userProfileRepository.findById(fakeUserId)).thenReturn(Optional.empty());

        UserProfileResponseDTO result = userProfileRestService.updateUserProfile(updateUserProfileRequestDTO);

        assertNull(result);
        verify(userProfileRepository).findById(fakeUserId);
        verify(userProfileRepository, never()).save(any(UserProfile.class));
    }

    @Test
    void testDeleteUserProfile() {
        when(jwtUtils.getCurrentUsername()).thenReturn("admin");
        when(userProfileRepository.findByUsername("admin")).thenReturn(adminUser);
        when(userProfileRepository.findById(existingUserId)).thenReturn(Optional.of(userProfile));
        when(userProfileRepository.save(any(UserProfile.class))).thenAnswer(invocation -> {
            UserProfile savedUser = invocation.getArgument(0);
            savedUser.setDeletedAt(LocalDateTime.now());
            return savedUser;
        });

        UserProfileResponseDTO result = userProfileRestService.deleteUserProfile(existingUserId);

        assertNotNull(result);
        verify(userProfileRepository).findById(existingUserId);
        verify(userProfileRepository).save(any(UserProfile.class));
    }

    @Test
    void testDeleteUserProfileNotFound() {
        when(userProfileRepository.findById(fakeUserId)).thenReturn(Optional.empty());

        UserProfileResponseDTO result = userProfileRestService.deleteUserProfile(fakeUserId);

        assertNull(result);
        verify(userProfileRepository).findById(fakeUserId);
        verify(userProfileRepository, never()).save(any(UserProfile.class));
    }

    @Test
    void testAgeCalculation() {
        when(jwtUtils.getCurrentUsername()).thenReturn("admin");
        when(userProfileRepository.findByUsername("admin")).thenReturn(adminUser);
        UserProfile youngUser = UserProfile.builder()
                .id(UUID.randomUUID())
                .name("Young User")
                .birthdate(LocalDate.now().minusYears(20))
                .build();
        
        UserProfile middleAgedUser = UserProfile.builder()
                .id(UUID.randomUUID())
                .name("Middle Aged User")
                .birthdate(LocalDate.now().minusYears(30))  
                .build();
                
        UserProfile oldUser = UserProfile.builder()
                .id(UUID.randomUUID())
                .name("Old User")
                .birthdate(LocalDate.now().minusYears(50))
                .build();

        when(userProfileRepository.findById(any(UUID.class)))
                .thenReturn(Optional.of(youngUser))
                .thenReturn(Optional.of(middleAgedUser))
                .thenReturn(Optional.of(oldUser));

        UserProfileResponseDTO youngResult = userProfileRestService.getUserProfile(youngUser.getId());
        UserProfileResponseDTO middleResult = userProfileRestService.getUserProfile(middleAgedUser.getId());
        UserProfileResponseDTO oldResult = userProfileRestService.getUserProfile(oldUser.getId());

        assertEquals("18-25", youngResult.getAgeGroup());
        assertEquals("26-35", middleResult.getAgeGroup());
        assertEquals("45+", oldResult.getAgeGroup());
    }

    @Test
    void testConvertListToStringWithEmptyList() {
        when(userProfileRepository.findByUsername("newuser")).thenReturn(null);
        Role userRole = new Role(); userRole.setRoleName("User");
        when(roleRepository.findByRoleName("User")).thenReturn(java.util.Optional.of(userRole));
        addUserProfileRequestDTO.setHobbies(new ArrayList<>());
        addUserProfileRequestDTO.setInterests(null);
        
        when(userProfileRepository.save(any(UserProfile.class))).thenReturn(userProfile);

        UserProfileResponseDTO result = userProfileRestService.createUserProfile(addUserProfileRequestDTO);

        assertNotNull(result);
        verify(userProfileRepository).save(any(UserProfile.class));
    }
}
