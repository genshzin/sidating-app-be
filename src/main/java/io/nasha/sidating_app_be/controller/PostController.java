package io.nasha.sidating_app_be.controller;
import io.nasha.sidating_app_be.model.UserProfile;
import io.nasha.sidating_app_be.model.Post;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import java.time.LocalDateTime;
import java.util.*;

@Controller
@RequestMapping("/posts")
public class PostController {
    private final List<Post> postDB = new ArrayList<>();
    private final UserProfileController userProfileController;

    public PostController(UserProfileController userProfileController) {
        this.userProfileController = userProfileController;
        List<UserProfile> users = userProfileController.getAllProfiles();
            postDB.add(Post.builder()
                    .id(UUID.randomUUID())
                    .userProfileId(users.get(0).getId())
                    .userProfile(users.get(0))
                    .imageUrl("https://i.pinimg.com/736x/7d/1b/b3/7d1bb316bf9bf980a61c9ad9af00eb67.jpg")
                    .caption("🥀🥀🥀")
                    .createdAt(LocalDateTime.now())
                    .build());

            postDB.add(Post.builder()
                    .id(UUID.randomUUID())
                    .userProfileId(users.get(1).getId())
                    .userProfile(users.get(1))
                    .imageUrl("https://i.pinimg.com/736x/5c/28/79/5c287944d7d07218339e507028c0b664.jpg")
                    .caption("ni hao fineshyt")
                    .createdAt(LocalDateTime.now().minusDays(1))
                    .build());
    }

    public List<Post> getAllPosts() {
        return postDB;
    }

    @GetMapping
    public String getAllPosts(
            @RequestParam(required = false) UUID userId,
            @RequestParam(defaultValue = "Newest First") String sort,
            Model model) {

        List<Post> filteredPosts = new ArrayList<>(postDB);
        if (userId != null) {
            filteredPosts.removeIf(post -> !post.getUserProfileId().equals(userId));
        }

        filteredPosts.sort((p1, p2) -> {
            if ("Oldest First".equalsIgnoreCase(sort)) {
                return p1.getCreatedAt().compareTo(p2.getCreatedAt());
            } else {
                return p2.getCreatedAt().compareTo(p1.getCreatedAt());
            }
        });

        model.addAttribute("posts", filteredPosts);
        model.addAttribute("users", userProfileController.getAllProfiles());
        model.addAttribute("selectedUserId", userId);
        model.addAttribute("selectedSort", sort);
        return "posts/view-all";
    }

    @GetMapping("/{id}")
    public String getPostById(@PathVariable UUID id, Model model, RedirectAttributes redirectAttributes) {
        Optional<Post> postOptional = postDB.stream().filter(p -> p.getId().equals(id)).findFirst();
        if (postOptional.isPresent()) {
            model.addAttribute("post", postOptional.get());
            return "posts/detail";
        } else {
            model.addAttribute("title", "Post Not Found");
            model.addAttribute("message", "Post with ID " + id + " not found.");
            return "error/404";
        }
    }

    @GetMapping("/create")
    public String showCreateForm(Model model) {
        model.addAttribute("post", new Post());
        model.addAttribute("users", userProfileController.getAllProfiles());
        model.addAttribute("isEdit", false);
        return "posts/form";
    }

    @PostMapping("/create")
    public String createPost(@ModelAttribute Post post, RedirectAttributes redirectAttributes) {
        post.setId(UUID.randomUUID());
        post.setCreatedAt(LocalDateTime.now());

        userProfileController.getAllProfiles().stream()
                .filter(user -> user.getId().equals(post.getUserProfileId()))
                .findFirst()
                .ifPresent(post::setUserProfile);

        if (post.getUserProfile() != null) {
            postDB.add(post);
            redirectAttributes.addFlashAttribute("successMessage", "Post created successfully!");
        } else {
            redirectAttributes.addFlashAttribute("errorMessage", "Could not create post: User not found.");
        }
        return "redirect:/posts";
    }

    @GetMapping("/update/{id}")
    public String showUpdateForm(@PathVariable UUID id, Model model, RedirectAttributes redirectAttributes) {
        Optional<Post> postOptional = postDB.stream().filter(p -> p.getId().equals(id)).findFirst();
        if (postOptional.isPresent()) {
            model.addAttribute("post", postOptional.get());
            model.addAttribute("isEdit", true);
            return "posts/form";
        } else {
            model.addAttribute("title", "Post Not Found");
            model.addAttribute("message", "Post with ID " + id + " not found.");
            return "error/404";
        }
    }

    @PutMapping("/update/{id}")
    public String updatePost(@PathVariable UUID id, @ModelAttribute Post updatedPost, RedirectAttributes redirectAttributes, Model model) {
        Optional<Post> postOptional = postDB.stream().filter(p -> p.getId().equals(id)).findFirst();
        if (postOptional.isPresent()) {
            Post existingPost = postOptional.get();
            existingPost.setImageUrl(updatedPost.getImageUrl());
            existingPost.setCaption(updatedPost.getCaption());
            redirectAttributes.addFlashAttribute("successMessage", "Post updated successfully!");
            return "redirect:/posts";
        } else {
            model.addAttribute("title", "Post Not Found");
            model.addAttribute("message", "Post with ID " + id + " not found.");
            return "error/404";
        }
    }

    @DeleteMapping("/delete/{id}")
    public String deletePost(@PathVariable UUID id, RedirectAttributes redirectAttributes) {
        boolean removed = postDB.removeIf(post -> post.getId().equals(id));
        if (removed) {
            redirectAttributes.addFlashAttribute("successMessage", "Post deleted successfully!");
        } else {
            redirectAttributes.addFlashAttribute("errorMessage", "Post not found!");
        }
        return "redirect:/posts";
    }
}
