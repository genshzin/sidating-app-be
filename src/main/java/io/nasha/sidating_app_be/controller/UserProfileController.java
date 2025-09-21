package io.nasha.sidating_app_be.controller;

import java.util.List;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import io.nasha.sidating_app_be.dto.user.CreateUserDto;
import io.nasha.sidating_app_be.dto.user.ReadUserProfileDto;
import io.nasha.sidating_app_be.dto.user.UpdateUserDto;
import io.nasha.sidating_app_be.model.UserProfile;
import io.nasha.sidating_app_be.service.UserProfileService;
import jakarta.validation.Valid;

@Controller
@RequestMapping("/profile")
public class UserProfileController {

    @Autowired
    private UserProfileService userProfileService;

    @GetMapping
    public String getAllProfile(Model model) {
        List<ReadUserProfileDto> userProfiles = userProfileService.getAllUserProfileDto();
        model.addAttribute("userProfiles", userProfiles);
        return "profile/view-all";
    }

    @GetMapping("/{id}")
    public String getProfileById(@PathVariable UUID id, Model model) {
        UserProfile userProfile = userProfileService.getUserProfile(id);
        if (userProfile == null) {
            model.addAttribute("title", "Profile Not Found");
            model.addAttribute("message", "Profile with ID " + id + " not found.");
            return "error/404";
        }
        model.addAttribute("userProfile", userProfile);
        return "profile/detail";
    }

    @GetMapping("/create")
    public String formProfile(Model model) {
        model.addAttribute("isEdit", false);
        model.addAttribute("userProfile", new CreateUserDto());
        return "profile/form";
    }

    @PostMapping("/create")
    public String createProfile(@Valid @ModelAttribute("userProfile") CreateUserDto createUserDto, BindingResult bindingResult, Model model, RedirectAttributes redirectAttributes) {
        if (bindingResult.hasErrors()) {
            model.addAttribute("isEdit", false);
            return "profile/form";
        }
        UserProfile createProfile = userProfileService.createUserProfile(createUserDto);
        redirectAttributes.addFlashAttribute("successMessage", "Successfully create new profile with ID " + createProfile.getId());
        return "redirect:/profile";
    }

    @GetMapping("/update/{id}")
    public String formEditProfile(@PathVariable UUID id, Model model) {
        UserProfile userProfile = userProfileService.getUserProfile(id);
        if (userProfile == null) {
            model.addAttribute("title", "Profile Not Found");
            model.addAttribute("message", "Profile with ID " + id + " not found.");
            return "error/404";
        }
        model.addAttribute("isEdit", true);
        model.addAttribute("userProfile", userProfile);
        model.addAttribute("profileId", id);
        return "profile/form";
    }

    @PutMapping("/update/{id}")
    public String updateProfile(@PathVariable UUID id, @Valid @ModelAttribute("userProfile") UpdateUserDto updateUserDto, BindingResult bindingResult, Model model, RedirectAttributes redirectAttributes) {
        if (bindingResult.hasErrors()) {
            model.addAttribute("isEdit", true);
            model.addAttribute("profileId", id);
            return "profile/form";
        }
        
        UserProfile userProfile = userProfileService.updateUserProfile(updateUserDto);
        if (userProfile == null) {
            redirectAttributes.addFlashAttribute("errorMessage", "Profile with ID " + id + " not found.");
        } else {
            redirectAttributes.addFlashAttribute("successMessage", "Successfully update profile with ID " + id);
        }
        return "redirect:/profile";
    }

    @DeleteMapping("/delete/{id}")
    public String deleteProfile(@PathVariable UUID id, RedirectAttributes redirectAttributes) {
        UserProfile userProfile = userProfileService.deleteProfile(id);
        if (userProfile != null) {
            redirectAttributes.addFlashAttribute("successMessage", "Successfully delete profile with ID " + id);
        } else {
            redirectAttributes.addFlashAttribute("errorMessage", "Profile with ID " + id + " not found.");
        }
        return "redirect:/profile";
    }
    
    @GetMapping("/match")
    public String showMatchPage(
            @RequestParam(required = false) UUID user1Id,
            @RequestParam(required = false) UUID user2Id,
            Model model) {
        List<UserProfile> userProfiles = userProfileService.getAllUserProfile();
        model.addAttribute("userProfiles", userProfiles);
        
        if (user1Id != null && user2Id != null) {
            if (user1Id.equals(user2Id)) {
                model.addAttribute("error", "Cannot match the same user with themselves");
                UserProfile user = userProfileService.getUserProfile(user1Id);
                model.addAttribute("user1", user);
                model.addAttribute("user2", user);
                return "profile/match";
            }
            
            UserProfile user1 = userProfileService.getUserProfile(user1Id);
            UserProfile user2 = userProfileService.getUserProfile(user2Id);
            
            if (user1 == null || user2 == null) {
                model.addAttribute("error", "One or both users not found");
                return "profile/match";
            }
            
            int score = userProfileService.getRandomMatchScore(user1Id, user2Id);
            model.addAttribute("user1", user1);
            model.addAttribute("user2", user2);
            model.addAttribute("matchScore", score);
            
            String matchMessage = userProfileService.getMatchMessage(score);
            model.addAttribute("matchMessage", matchMessage);

            String matchImage = userProfileService.getMatchImage(score);
            model.addAttribute("matchImage", matchImage);

        }
        
        return "profile/match";
    }

    @GetMapping("/search")
    public String searchProfiles(@RequestParam(required = false) String name, Model model) {
        List<ReadUserProfileDto> searchResults = userProfileService.searchUsersByName(name);
        model.addAttribute("userProfiles", searchResults);
        return "profile/view-all";
    }
}

