package io.nasha.sidating_app_be.service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.Period;
import java.util.List;
import java.util.Random;
import java.util.UUID;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import io.nasha.sidating_app_be.dto.user.CreateUserDto;
import io.nasha.sidating_app_be.dto.user.ReadUserProfileDto;
import io.nasha.sidating_app_be.dto.user.UpdateUserDto;
import io.nasha.sidating_app_be.model.UserProfile;
import io.nasha.sidating_app_be.repository.UserProfileRepository;

@Service
public class UserProfileServiceImpl implements UserProfileService {

    @Autowired
    private UserProfileRepository userProfileRepository;
    
    private Random random = new Random();
    

    public void setRandom(Random random) {
        this.random = random;
    }

    @Override
    public UserProfile createUserProfile(CreateUserDto dto) {
        UserProfile userProfile = UserProfile.builder()
                .id(UUID.randomUUID())
                .name(dto.getName())
                .nickname(dto.getNickname())
                .birthdate(dto.getBirthdate())
                .hobbies(dto.getHobbies())
                .location(dto.getLocation())
                .gender(dto.getGender())
                .bio(dto.getBio())
                .email(dto.getEmail())
                .phoneNumber(dto.getPhoneNumber())
                .interests(dto.getInterests())
                .build();
        
        return userProfileRepository.save(userProfile);
    }

    @Override
    public List<UserProfile> getAllUserProfile() {
        return userProfileRepository.findAll().stream()
            .filter(profile -> profile.getDeletedAt() == null)
            .collect(Collectors.toList());
    }
    
    @Override
    public List<ReadUserProfileDto> getAllUserProfileDto() {
        return userProfileRepository.findAll().stream()
            .filter(profile -> profile.getDeletedAt() == null)
            .map(this::convertToReadUserProfileDto)
            .collect(Collectors.toList());
    }

    @Override
    public UserProfile getUserProfile(UUID id) {
        return userProfileRepository.findById(id)
            .filter(profile -> profile.getDeletedAt() == null)
            .orElse(null);
    }
    
    @Override
    public ReadUserProfileDto getUserProfileDto(UUID id) {
        UserProfile userProfile = getUserProfile(id);
        if (userProfile == null) {
            return null;
        }
        return convertToReadUserProfileDto(userProfile);
    }

     @Override
    public UserProfile updateUserProfile(UpdateUserDto updateUserDto) {
        UserProfile userProfile = userProfileRepository.findById(updateUserDto.getId())
            .filter(profile -> profile.getDeletedAt() == null)
            .orElse(null);

        if (userProfile == null) return null;


        UserProfile updatedProfile = userProfile.toBuilder()
                .id(updateUserDto.getId())
                .name(updateUserDto.getName())
                .nickname(updateUserDto.getNickname())
                .birthdate(updateUserDto.getBirthdate() != null ? updateUserDto.getBirthdate() : userProfile.getBirthdate())
                .hobbies(updateUserDto.getHobbies())
                .location(updateUserDto.getLocation())
                .gender(updateUserDto.getGender())
                .bio(updateUserDto.getBio())
                .email(updateUserDto.getEmail())
                .phoneNumber(updateUserDto.getPhoneNumber())
                .interests(updateUserDto.getInterests())
                .isActive(updateUserDto.isActive())
                .build();
    
        return userProfileRepository.save(updatedProfile);
    }

    @Override
    public UserProfile deleteProfile(UUID id) {
        UserProfile userProfile = userProfileRepository.findById(id)
            .filter(profile -> profile.getDeletedAt() == null)
            .orElse(null);
        
        if (userProfile == null) return null;
        
        userProfile.setDeletedAt(LocalDateTime.now());
        return userProfileRepository.save(userProfile);
    }
    
    @Override
    public int getRandomMatchScore(UUID id1, UUID id2) {
        if (id1 == null || id2 == null) {
            return 0;
        }
        
        UserProfile user1 = getUserProfile(id1);
        UserProfile user2 = getUserProfile(id2);
        
        if (user1 == null || user2 == null || id1.equals(id2)) {
            return 0;
        }
        
        if (user1.getGender().equalsIgnoreCase(user2.getGender())) {
            return random.nextInt(50);
        } 
        return 50 + random.nextInt(51);
    }
    
    @Override
    public String getMatchMessage(int score) {
        if (score <= 50) {
            return "Sebatas Teman";
        } else if (score <= 70) {
            return "Teman Sejati";
        } else if (score <= 90) {
            return "Cocok";
        } else {
            return "Cinta Abadi";
        }
    }

    @Override
    public String getMatchImage(int score) {
        if (score <= 50) {
            return "https://image.idntimes.com/post/20250707/1000267415_0946f347-af1f-4e17-99fd-ac4c6d8f0b33.jpg";
        } else if (score <= 70) {
            return "https://pbs.twimg.com/media/FddMGmGVIAA1TZK.jpg";
        } else if (score <= 90) {
            return "https://i.pinimg.com/736x/ce/a8/9f/cea89fdbabc6429cc0cf192245ad75a5.jpg";
        } else {
            return "https://png.pngtree.com/background/20220714/original/pngtree-romantic-love-design-with-pink-picture-image_1606181.jpg";
        }
    }

    
    
    @Override
    public List<ReadUserProfileDto> searchUsersByName(String name) {
        if (name == null || name.trim().isEmpty()) {
            // If search term is empty, return all users
            return getAllUserProfileDto();
        }
        
        return userProfileRepository.findByNameContainingIgnoreCase(name).stream()
            .filter(profile -> profile.getDeletedAt() == null)
            .map(this::convertToReadUserProfileDto)
            .collect(Collectors.toList());
    }
    
    private ReadUserProfileDto convertToReadUserProfileDto(UserProfile userProfile) {
        Integer age = null;
        String ageGroup = null;
        
        if (userProfile.getBirthdate() != null) {
            age = Period.between(userProfile.getBirthdate(), LocalDate.now()).getYears();
            
            if (age >= 18 && age <= 25) {
                ageGroup = "18-25";
            } else if (age >= 26 && age <= 35) {
                ageGroup = "26-35";
            } else if (age >= 36 && age <= 45) {
                ageGroup = "36-45";
            } else if (age > 45) {
                ageGroup = "45+";
            }
        }
        
        return ReadUserProfileDto.builder()
            .id(userProfile.getId())
            .name(userProfile.getName())
            .nickname(userProfile.getNickname())
            .birthdate(userProfile.getBirthdate())
            .age(age)
            .ageGroup(ageGroup)
            .hobbies(userProfile.getHobbies())
            .gender(userProfile.getGender())
            .location(userProfile.getLocation())
            .email(userProfile.getEmail())
            .phoneNumber(userProfile.getPhoneNumber())
            .interests(userProfile.getInterests())
            .createdAt(userProfile.getCreatedAt())
            .updatedAt(userProfile.getUpdatedAt())
            .isActive(userProfile.isActive())
            .build();
    }
}
