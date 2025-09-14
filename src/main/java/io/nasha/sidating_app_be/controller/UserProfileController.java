package io.nasha.sidating_app_be.controller;

import java.util.List;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import io.nasha.sidating_app_be.model.UserProfile;
import io.nasha.sidating_app_be.service.UserProfileService;

@Controller
@RequestMapping("/profile")
public class UserProfileController {

    @Autowired
    private UserProfileService userProfileService;

    @GetMapping
    public String getAllProfile(Model model) {
        List<UserProfile> userProfileList = userProfileService.getAllUserProfile();
        model.addAttribute("userProfiles", userProfileList);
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
        model.addAttribute("userProfile", new UserProfile());
        return "profile/form";
    }

    @PostMapping("/create")
    public String createProfile(@ModelAttribute UserProfile userProfile, RedirectAttributes redirectAttributes) {
        userProfileService.createUserProfile(userProfile);
        redirectAttributes.addFlashAttribute("successMessage", "Successfully create new profile with ID " + userProfile.getId());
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
    public String updateProfile(@PathVariable UUID id, @ModelAttribute UserProfile updatedProfile, RedirectAttributes redirectAttributes) {
        UserProfile userProfile = userProfileService.updateUserProfile(updatedProfile);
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
            
            int score = userProfileService.matchScore(user1Id, user2Id);
            model.addAttribute("user1", user1);
            model.addAttribute("user2", user2);
            model.addAttribute("matchScore", score);
            
            if (score <= 50) {
                model.addAttribute("matchMessage", "Sebatas Teman");
                model.addAttribute("matchImage", "https://image.idntimes.com/post/20250707/1000267415_0946f347-af1f-4e17-99fd-ac4c6d8f0b33.jpg");
            } else if (score <= 70) {
                model.addAttribute("matchMessage", "Teman Sejati");
                model.addAttribute("matchImage", "https://pbs.twimg.com/media/FddMGmGVIAA1TZK.jpg");
            } else if (score <= 90) {
                model.addAttribute("matchMessage", "Cocok");
                model.addAttribute("matchImage", "https://i.pinimg.com/736x/ce/a8/9f/cea89fdbabc6429cc0cf192245ad75a5.jpg");
            } else {
                model.addAttribute("matchMessage", "Cinta Abadi");
                model.addAttribute("matchImage", "https://png.pngtree.com/background/20220714/original/pngtree-romantic-love-design-with-pink-picture-image_1606181.jpg");
            }
        }
        
        return "profile/match";
    }
}
