package io.nasha.sidating_app_be.service;

import io.nasha.sidating_app_be.model.UserProfile;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;


import java.time.LocalDate;
import java.util.Random;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class UserProfileServiceTest {
    
    private UserProfileServiceImpl service;
    private UserProfile user1, user2, user3, notExist, userNullId;
    
    @BeforeEach
    void setup() {
        service = new UserProfileServiceImpl();
        user1 = UserProfile.builder()
                .id(UUID.randomUUID())
                .name("Alice")
                .gender("FEMALE")
                .birthdate(LocalDate.of(2000, 1, 1))
                .build();
        user2 = UserProfile.builder()
                .id(UUID.randomUUID())
                .name("Bob")
                .gender("FEMALE")
                .birthdate(LocalDate.of(2001, 2, 2))
                .build();
        notExist = UserProfile.builder()
                .id(UUID.randomUUID())
                .name("Charlie")
                .gender("MALE")
                .birthdate(LocalDate.of(1999, 1, 1))
                .build();
        userNullId = UserProfile.builder()
                .id(null)
                .name("nullId")
                .gender("MALE")
                .birthdate(LocalDate.of(1990, 1, 1))
                .build();
    }
    
    @Test
    void testCreateAndGetUserProfile() {
        service.createUserProfile(user1);
        service.createUserProfile(user2);
        assertEquals(2, service.getAllUserProfile().size());
        assertEquals(user1.getName(), service.getUserProfile(user1.getId()).getName());
    }
    
    @Test
    void testUpdateUserProfile() {
        service.createUserProfile(user1);
        user1.setName("Updated");
        UserProfile updated = service.updateUserProfile(user1);
        assertNotNull(updated);
        assertEquals("Updated", updated.getName());
        assertNull(service.updateUserProfile(notExist));
        assertNull(service.updateUserProfile(userNullId));
    }
    
    @Test
    void testDeleteUserProfile() {
        service.createUserProfile(user1);
        UserProfile deleted = service.deleteProfile(user1.getId());
        assertNotNull(deleted);
        assertNull(service.getUserProfile(user1.getId()));
        assertNull(service.deleteProfile(UUID.randomUUID()));
        assertNull(service.deleteProfile(null));
    }
    
    
    @Test
    void testMatchScoreSameGender() {
        
        service.createUserProfile(user1); 
        service.createUserProfile(user2); 
        
        
        Random mockRandom = mock(Random.class);
        when(mockRandom.nextInt(50)).thenReturn(25); 
        
        
        UserProfileServiceImpl serviceWithMockRandom = new UserProfileServiceImpl();
        serviceWithMockRandom.setRandom(mockRandom);
        
        
        serviceWithMockRandom.createUserProfile(user1);
        serviceWithMockRandom.createUserProfile(user2);
        
        
        int score = serviceWithMockRandom.matchScore(user1.getId(), user2.getId());
        assertEquals(25, score);
    }
    
    @Test
    void testMatchScoreDifferentGender() {
        user3 = UserProfile.builder()
                .id(UUID.randomUUID())
                .name("Charlie")
                .gender("MALE")
                .birthdate(LocalDate.of(1999, 3, 3))
                .build();
                
        service.createUserProfile(user1); 
        service.createUserProfile(user3); 
        
        
        Random mockRandom = mock(Random.class);
        when(mockRandom.nextInt(51)).thenReturn(25); 
        
        
        UserProfileServiceImpl serviceWithMockRandom = new UserProfileServiceImpl();
        serviceWithMockRandom.setRandom(mockRandom);
        
        
        serviceWithMockRandom.createUserProfile(user1);
        serviceWithMockRandom.createUserProfile(user3);
        
        
        int score = serviceWithMockRandom.matchScore(user1.getId(), user3.getId());
        assertEquals(75, score); 
    }
    
    
}
