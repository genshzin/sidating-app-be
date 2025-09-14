package io.nasha.sidating_app_be.service;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import java.util.UUID;

import org.apache.catalina.User;
import org.springframework.stereotype.Service;

import io.nasha.sidating_app_be.model.UserProfile;

@Service
public class UserProfileServiceImpl implements UserProfileService {

    private final List<UserProfile> userProfileDB = new ArrayList<>();
    private Random random = new Random();
    
    // For testing purposes
    public void setRandom(Random random) {
        this.random = random;
    }

    // public UserProfileServiceImpl() {
    //     userProfileDB.add(UserProfile.builder()
    //             .id(UUID.randomUUID())
    //             .name("Muhammad Hafiz")
    //             .nickname("Hafiz")
    //             .birthdate(LocalDate.of(2004, 8, 16))
    //             .hobbies("Coding")
    //             .gender("Male")
    //             .location("Jakarta")
    //             .bio("Information System Student.")
    //             .email("hafiz@example.com")
    //             .phoneNumber("081234567890")
    //             .interests("Technology, Startups, AI")
    //             .createdAt(LocalDate.now())
    //             .updatedAt(LocalDate.now())
    //             .isActive(true)
    //             .build());

    //     userProfileDB.add(UserProfile.builder()
    //             .id(UUID.randomUUID())
    //             .name("Dek Depe")
    //             .nickname("Depe")
    //             .birthdate(LocalDate.of(2001, 8, 10))
    //             .hobbies("Traveling")
    //             .gender("Female")
    //             .location("Depok")
    //             .bio("Master Coder.")
    //             .email("depe@example.com")
    //             .phoneNumber("082345678901")
    //             .interests("Traveling, Technology")
    //             .createdAt(LocalDate.now())
    //             .updatedAt(LocalDate.now())
    //             .isActive(true)
    //             .build());
    // }

    @Override
    public UserProfile createUserProfile(UserProfile userProfile) {
        userProfile.setId(UUID.randomUUID());
        userProfile.setCreatedAt(LocalDate.now());
        userProfile.setUpdatedAt(LocalDate.now());
        userProfileDB.add(userProfile);
        return userProfile;
    }

    @Override
    public List<UserProfile> getAllUserProfile() {
        return userProfileDB;
    }

    @Override
    public UserProfile getUserProfile(UUID id) {
        for (UserProfile userProfile : userProfileDB) {
            if (id.equals(userProfile.getId())) {
                return userProfile;
            }
        }
        return null;
    }

    @Override
    public UserProfile updateUserProfile(UserProfile updatedUserProfile) {
        for (int i = 0; i < userProfileDB.size(); i++) {
            if (userProfileDB.get(i).getId().equals(updatedUserProfile.getId())) {
                updatedUserProfile.setCreatedAt(userProfileDB.get(i).getCreatedAt());
                updatedUserProfile.setUpdatedAt(LocalDate.now());
                userProfileDB.set(i, updatedUserProfile);
                return updatedUserProfile;
            }
        }
        return null;
    }

    @Override
    public UserProfile deleteProfile(UUID id) {
        for (UserProfile userProfile : userProfileDB) {
            if (id.equals(userProfile.getId())) {
                userProfileDB.remove(userProfile);
                return userProfile;
            }
        }
        return null;
    }
    
    @Override
    public int matchScore(UUID id1, UUID id2) {
        UserProfile user1 = getUserProfile(id1);
        UserProfile user2 = getUserProfile(id2);
        
        if (user1.getGender().equalsIgnoreCase(user2.getGender())) {
                return random.nextInt(50);
            } 
        return 50 + random.nextInt(51);
    }
}
