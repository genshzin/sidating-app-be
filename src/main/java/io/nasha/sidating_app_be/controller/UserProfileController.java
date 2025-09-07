package io.nasha.sidating_app_be.controller;

import io.nasha.sidating_app_be.model.UserProfile;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.time.LocalDate;
import java.util.*;

@Controller
@RequestMapping("/profile")
public class UserProfileController {
    private final List<UserProfile> userProfileDB = new ArrayList<>();

    public UserProfileController() {
        userProfileDB.add(UserProfile.builder()
                .id(UUID.randomUUID())
                .name("Muhammad Hafiz")
                .nickname("Hafiz")
                .birthdate(LocalDate.of(2004, 8, 16))
                .hobbies("Coding")
                .gender("Male")
                .location("Jakarta")
                .bio("Information System Student.")
                .email("hafiz@example.com")
                .phoneNumber("081234567890")
                .interests("Technology, Startups, AI")
                .createdAt(LocalDate.now())
                .updatedAt(LocalDate.now())
                .isActive(true)
                .build());

        userProfileDB.add(UserProfile.builder()
                .id(UUID.randomUUID())
                .name("Dek Depe")
                .nickname("Depe")
                .birthdate(LocalDate.of(2001, 8, 10))
                .hobbies("Traveling")
                .gender("Female")
                .location("Depok")
                .bio("Master Coder.")
                .email("depe@example.com")
                .phoneNumber("082345678901")
                .interests("Traveling, Technology")
                .createdAt(LocalDate.now())
                .updatedAt(LocalDate.now())
                .isActive(true)
                .build());
    }

    public List<UserProfile> getAllProfiles() {
        return userProfileDB;
    }

    @GetMapping
    public String getAllProfiles(Model model) {
        model.addAttribute("userProfiles", userProfileDB);
        return "profile/view-all";
    }

    @GetMapping("/{id}")
    public String getProfileById(@PathVariable UUID id, Model model) {
        Optional<UserProfile> userProfileOptional = userProfileDB.stream()
                .filter(user -> user.getId().equals(id))
                .findFirst();

        if (userProfileOptional.isEmpty()) {
            model.addAttribute("title", "Profile Not Found");
            model.addAttribute("message", "Profile with ID " + id + " not found.");
            return "error/404";
        }

        model.addAttribute("userProfile", userProfileOptional.get());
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
        userProfile.setId(UUID.randomUUID());
        userProfile.setCreatedAt(LocalDate.now());
        userProfile.setUpdatedAt(LocalDate.now());
        userProfileDB.add(userProfile);

        redirectAttributes.addFlashAttribute("successMessage", "Successfully created new profile with ID " + userProfile.getId());
        return "redirect:/profile";
    }

    @GetMapping("/update/{id}")
    public String formEditProfile(@PathVariable UUID id, Model model) {
        Optional<UserProfile> userProfileOptional = userProfileDB.stream()
                .filter(user -> user.getId().equals(id))
                .findFirst();

        if (userProfileOptional.isEmpty()) {
            model.addAttribute("title", "Profile Not Found");
            model.addAttribute("message", "Profile with ID " + id + " not found.");
            model.addAttribute("profileId", id);
            return "error/404";
        }

        model.addAttribute("isEdit", true);
        model.addAttribute("userProfile", userProfileOptional.get());
        model.addAttribute("profileId", id);
        return "profile/form";
    }

    @PutMapping("/update/{id}")
    public String updateProfile(@PathVariable UUID id, @ModelAttribute UserProfile updatedProfile, RedirectAttributes redirectAttributes) {
        for (int i = 0; i < userProfileDB.size(); i++) {
            if (userProfileDB.get(i).getId().equals(id)) {
                updatedProfile.setId(id);
                updatedProfile.setCreatedAt(userProfileDB.get(i).getCreatedAt());
                updatedProfile.setUpdatedAt(LocalDate.now());
                userProfileDB.set(i, updatedProfile);

                redirectAttributes.addFlashAttribute("successMessage", "Successfully updated profile with ID " + id);
                break;
            }
        }
        return "redirect:/profile";
    }

    @DeleteMapping("/delete/{id}")
    public String deleteProfile(@PathVariable UUID id, RedirectAttributes redirectAttributes) {
        boolean removed = userProfileDB.removeIf(userProfile -> userProfile.getId().equals(id));

        if (removed) {
            redirectAttributes.addFlashAttribute("successMessage", "Successfully deleted profile with ID " + id);
        } else {
            redirectAttributes.addFlashAttribute("errorMessage", "Profile with ID " + id + " not found.");
        }

        return "redirect:/profile";
    }
}
