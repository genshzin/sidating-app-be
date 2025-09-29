package io.nasha.sidating_app_be.controller;

import io.nasha.sidating_app_be.dto.post.CreatePostDto;
import io.nasha.sidating_app_be.dto.post.ReadPostDto;
import io.nasha.sidating_app_be.dto.post.UpdatePostDto;
import io.nasha.sidating_app_be.model.Post;
import io.nasha.sidating_app_be.service.PostService;
import io.nasha.sidating_app_be.service.UserProfileService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import jakarta.validation.Valid;

import java.util.List;
import java.util.UUID;

@Controller
@RequestMapping("/posts")
public class PostController {
    @Autowired
    private PostService postService;
    
    @Autowired
    private UserProfileService userProfileService;

    @GetMapping
    public String getAllPosts(@RequestParam(required = false) UUID userId,
                              @RequestParam(defaultValue = "desc") String sort,
                              Model model) {
        List<ReadPostDto> filteredPosts = postService.getAllPost(userId, sort);
        model.addAttribute("posts", filteredPosts);
        model.addAttribute("userProfiles", userProfileService.getAllUserProfile());
        model.addAttribute("selectedUserId", userId);
        model.addAttribute("selectedSort", sort);
        return "post/view-all";
    }

    @GetMapping("/{id}")
    public String getPost(@PathVariable UUID id, Model model) {
        ReadPostDto post = postService.getPost(id);
        if (post == null) {
            model.addAttribute("title", "Post Not Found");
            model.addAttribute("message", "post with ID " + id + " not found.");
            return "error/404";
        }
        model.addAttribute("post", post);
        model.addAttribute("userProfiles", userProfileService.getAllUserProfile());
        return "post/detail";
    }

    @GetMapping("/create")
    public String createPostForm(Model model) {
        model.addAttribute("createPostDto", new CreatePostDto());
        model.addAttribute("userProfiles", userProfileService.getAllUserProfile());
        model.addAttribute("isEdit", false);
        return "post/form";
    }

    @PostMapping("/create")
    public String createPost(@Valid @ModelAttribute("createPostDto") CreatePostDto createPostDto, 
                             BindingResult bindingResult, 
                             Model model, 
                             RedirectAttributes redirectAttributes) {
        if (bindingResult.hasErrors()) {
            model.addAttribute("userProfiles", userProfileService.getAllUserProfile());
            model.addAttribute("isEdit", false);
            return "post/form";
        }
        
        Post newPost = postService.createPost(createPostDto);
        if (newPost == null) {
            redirectAttributes.addFlashAttribute("errorMessage", "Failed create new post");
            return "redirect:/posts";
        }
        redirectAttributes.addFlashAttribute("successMessage", "Successfully create new post");
        return "redirect:/posts";
    }

    @GetMapping("/update/{id}")
    public String updatePostForm(@PathVariable UUID id, Model model) {
        ReadPostDto postDto = postService.getPost(id);
        if (postDto == null) {
            model.addAttribute("title", "Post Not Found");
            model.addAttribute("message", "post with ID " + id + " not found.");
            return "error/404";
        }
        
        UpdatePostDto updatePostDto = UpdatePostDto.builder()
            .id(postDto.getId())
            .userProfileId(postDto.getUserProfileId())
            .imageUrl(postDto.getImageUrl())
            .caption(postDto.getCaption())
            .build();
            
        model.addAttribute("updatePostDto", updatePostDto);
        model.addAttribute("userProfiles", userProfileService.getAllUserProfile());
        model.addAttribute("isEdit", true);
        return "post/form";
    }

    @PostMapping("/update/{id}")
    public String updatePost(@PathVariable UUID id, 
                            @Valid @ModelAttribute("updatePostDto") UpdatePostDto updatePostDto,
                            BindingResult bindingResult, 
                            Model model, 
                            RedirectAttributes redirectAttributes) {
        if (bindingResult.hasErrors()) {
            model.addAttribute("userProfiles", userProfileService.getAllUserProfile());
            model.addAttribute("isEdit", true);
            return "post/form";
        }
        
        Post updatedPost = postService.updatePost(updatePostDto);
        if (updatedPost == null) {
            redirectAttributes.addFlashAttribute("errorMessage", "Post with ID " + id + " not found.");
            return "redirect:/posts";
        }
        redirectAttributes.addFlashAttribute("successMessage", "Successfully update post with ID " + id);
        return "redirect:/posts";
    }

    @PostMapping("/delete/{id}")
    public String deletePostForm(@PathVariable UUID id, RedirectAttributes redirectAttributes) {
        Post removedPost = postService.deletePost(id);
        if (removedPost != null) {
            redirectAttributes.addFlashAttribute("successMessage", "Successfully delete post with ID " + id);
        } else {
            redirectAttributes.addFlashAttribute("errorMessage", "Post with ID " + id + " not found.");
        }
        return "redirect:/posts";
    }
    
    @DeleteMapping("/delete/{id}")
    public String deletePost(@PathVariable UUID id, RedirectAttributes redirectAttributes) {
        Post removedPost = postService.deletePost(id);
        if (removedPost != null) {
            redirectAttributes.addFlashAttribute("successMessage", "Successfully delete post with ID " + id);
        } else {
            redirectAttributes.addFlashAttribute("errorMessage", "Post with ID " + id + " not found.");
        }
        return "redirect:/posts";
    }
    
    @PostMapping("/{id}/like")
    public String likePost(@PathVariable UUID id, @RequestParam UUID userId, RedirectAttributes redirectAttributes) {
        Post likedPost = postService.likePost(id, userId);
        if (likedPost == null) {
            redirectAttributes.addFlashAttribute("errorMessage", "Failed to like the post.");
        } else {
            redirectAttributes.addFlashAttribute("successMessage", "Post liked!");
        }
        return "redirect:/posts/" + id;
    }
}
