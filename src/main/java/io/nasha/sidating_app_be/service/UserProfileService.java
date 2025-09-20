package io.nasha.sidating_app_be.service;

import java.util.List;
import java.util.UUID;

import io.nasha.sidating_app_be.model.UserProfile;

public interface UserProfileService {

    UserProfile createUserProfile(UserProfile userProfile);

    List<UserProfile> getAllUserProfile();

    UserProfile getUserProfile(UUID id);

    UserProfile updateUserProfile(UserProfile userProfile);

    UserProfile deleteProfile(UUID id);
    
    int matchScore(UUID id1, UUID id2);
}
