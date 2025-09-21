package io.nasha.sidating_app_be.service;

import java.util.List;
import java.util.UUID;

import io.nasha.sidating_app_be.dto.user.CreateUserDto;
import io.nasha.sidating_app_be.dto.user.ReadUserProfileDto;
import io.nasha.sidating_app_be.dto.user.UpdateUserDto;
import io.nasha.sidating_app_be.model.UserProfile;

public interface UserProfileService {

    UserProfile createUserProfile(CreateUserDto createUserDto);

    List<UserProfile> getAllUserProfile();
    
    List<ReadUserProfileDto> getAllUserProfileDto();

    UserProfile getUserProfile(UUID id);
    
    ReadUserProfileDto getUserProfileDto(UUID id);

    UserProfile updateUserProfile(UpdateUserDto updateUserDto);

    UserProfile deleteProfile(UUID id);

    int getRandomMatchScore(UUID id1, UUID id2);
    
    String getMatchMessage(int score);

    String getMatchImage(int score);

    List<ReadUserProfileDto> searchUsersByName(String name);
}
