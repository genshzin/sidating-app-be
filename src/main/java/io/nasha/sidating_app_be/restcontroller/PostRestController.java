package io.nasha.sidating_app_be.restcontroller;

import io.nasha.sidating_app_be.restdto.request.post.CreatePostRequestDTO;
import io.nasha.sidating_app_be.restdto.request.post.UpdatePostRequestDTO;
import io.nasha.sidating_app_be.restdto.request.post.DeletePostRequestDTO;
import io.nasha.sidating_app_be.restdto.request.post.LikePostRequestDTO;
import io.nasha.sidating_app_be.restdto.response.BaseResponseDTO;
import io.nasha.sidating_app_be.restdto.response.post.PostResponseDTO;
import io.nasha.sidating_app_be.restservice.PostRestService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;
import org.springframework.validation.BindingResult;
import org.springframework.validation.FieldError;

import java.util.Date;
import java.util.List;
import java.util.Random;
import java.util.UUID;

@RestController
@RequestMapping("/api")
public class PostRestController {

    @Autowired
    private PostRestService postRestService;

    public static final String BASE_URL = "/posts";
    public static final String VIEW_POST_DETAIL = BASE_URL + "/{id}";
    public static final String CREATE_POST = BASE_URL + "/create";
    public static final String UPDATE_POST = BASE_URL + "/update";
    public static final String DELETE_POST = BASE_URL + "/delete";
    public static final String LIKE_POST = BASE_URL + "/like";
    public static final String RANDOM_ENDPOINT = "/random";

    @GetMapping(BASE_URL)
    public ResponseEntity<BaseResponseDTO<List<PostResponseDTO>>> getAllPosts(
            @RequestParam(required = false) UUID userId) {
        var baseResponseDTO = new BaseResponseDTO<List<PostResponseDTO>>();

        List<PostResponseDTO> posts;
        
        if (userId != null) {
            posts = postRestService.getPostByUserId(userId);
        } else {
            posts = postRestService.getAllPosts();
        }

        baseResponseDTO.setStatus(HttpStatus.OK.value());
        baseResponseDTO.setMessage("Posts retrieved successfully");
        baseResponseDTO.setTimestamp(new Date());
        baseResponseDTO.setData(posts);
        return new ResponseEntity<>(baseResponseDTO, HttpStatus.OK);
    }

    @GetMapping(VIEW_POST_DETAIL)
    public ResponseEntity<BaseResponseDTO<PostResponseDTO>> getPostDetail(@PathVariable UUID id) {
        var baseResponseDTO = new BaseResponseDTO<PostResponseDTO>();

        PostResponseDTO post = postRestService.getPostById(id);

        if (post == null) {
            baseResponseDTO.setStatus(HttpStatus.NOT_FOUND.value());
            baseResponseDTO.setMessage("Post with id " + id + " not found");
            baseResponseDTO.setTimestamp(new Date());
            baseResponseDTO.setData(null);
            return new ResponseEntity<>(baseResponseDTO, HttpStatus.NOT_FOUND);
        }

        baseResponseDTO.setStatus(HttpStatus.OK.value());
        baseResponseDTO.setMessage("Post retrieved successfully");
        baseResponseDTO.setTimestamp(new Date());
        baseResponseDTO.setData(post);
        return new ResponseEntity<>(baseResponseDTO, HttpStatus.OK);
    }

    @PostMapping(CREATE_POST)
    public ResponseEntity<BaseResponseDTO<PostResponseDTO>> createPost(
            @Valid @RequestBody CreatePostRequestDTO createPostRequestDTO,
            BindingResult bindingResult) {

        var baseResponseDTO = new BaseResponseDTO<PostResponseDTO>();

        if (bindingResult.hasFieldErrors()) {
            StringBuilder errorMessages = new StringBuilder();
            for (FieldError error : bindingResult.getFieldErrors()) {
                errorMessages.append(error.getDefaultMessage()).append("; ");
            }
            baseResponseDTO.setStatus(HttpStatus.BAD_REQUEST.value());
            baseResponseDTO.setMessage(errorMessages.toString());
            baseResponseDTO.setTimestamp(new Date());
            baseResponseDTO.setData(null);
            return new ResponseEntity<>(baseResponseDTO, HttpStatus.BAD_REQUEST);
        }

        PostResponseDTO post = postRestService.createPost(createPostRequestDTO);

        baseResponseDTO.setStatus(HttpStatus.OK.value());
        baseResponseDTO.setMessage("Post created successfully");
        baseResponseDTO.setTimestamp(new Date());
        baseResponseDTO.setData(post);
        return new ResponseEntity<>(baseResponseDTO, HttpStatus.OK);
    }

    @PutMapping(UPDATE_POST)
    public ResponseEntity<BaseResponseDTO<PostResponseDTO>> updatePost(
            @Valid @RequestBody UpdatePostRequestDTO updatePostRequestDTO,
            BindingResult bindingResult) {

        var baseResponseDTO = new BaseResponseDTO<PostResponseDTO>();

        if (bindingResult.hasFieldErrors()) {
            StringBuilder errorMessages = new StringBuilder();
            for (FieldError error : bindingResult.getFieldErrors()) {
                errorMessages.append(error.getDefaultMessage()).append("; ");
            }
            baseResponseDTO.setStatus(HttpStatus.BAD_REQUEST.value());
            baseResponseDTO.setMessage(errorMessages.toString());
            baseResponseDTO.setTimestamp(new Date());
            baseResponseDTO.setData(null);
            return new ResponseEntity<>(baseResponseDTO, HttpStatus.BAD_REQUEST);
        }

        try {
            PostResponseDTO post = postRestService.updatePost(updatePostRequestDTO);
            if (post == null) {
                baseResponseDTO.setStatus(HttpStatus.INTERNAL_SERVER_ERROR.value());
                baseResponseDTO.setMessage("Failed to update post: Post with id " + updatePostRequestDTO.getId() + " not found.");
                baseResponseDTO.setTimestamp(new Date());
                baseResponseDTO.setData(null);
                return new ResponseEntity<>(baseResponseDTO, HttpStatus.INTERNAL_SERVER_ERROR);
            }
            baseResponseDTO.setStatus(HttpStatus.OK.value());
            baseResponseDTO.setMessage("Post updated successfully");
            baseResponseDTO.setTimestamp(new Date());
            baseResponseDTO.setData(post);
            return new ResponseEntity<>(baseResponseDTO, HttpStatus.OK);
        } catch (SecurityException ex) {
            baseResponseDTO.setStatus(HttpStatus.INTERNAL_SERVER_ERROR.value());
            baseResponseDTO.setMessage("Failed to update post: You are not authorized to edit this post");
            baseResponseDTO.setTimestamp(new Date());
            baseResponseDTO.setData(null);
            return new ResponseEntity<>(baseResponseDTO, HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    @DeleteMapping(DELETE_POST)
    public ResponseEntity<BaseResponseDTO<Void>> deletePost(
            @Valid @RequestBody DeletePostRequestDTO deletePostRequestDTO,
            BindingResult bindingResult) {

        var baseResponseDTO = new BaseResponseDTO<Void>();

        if (bindingResult.hasFieldErrors()) {
            StringBuilder errorMessages = new StringBuilder();
            for (FieldError error : bindingResult.getFieldErrors()) {
                errorMessages.append(error.getDefaultMessage()).append("; ");
            }
            baseResponseDTO.setStatus(HttpStatus.BAD_REQUEST.value());
            baseResponseDTO.setMessage(errorMessages.toString());
            baseResponseDTO.setTimestamp(new Date());
            baseResponseDTO.setData(null);
            return new ResponseEntity<>(baseResponseDTO, HttpStatus.BAD_REQUEST);
        }

        try {
            boolean deleted = postRestService.deletePost(deletePostRequestDTO);
            if (!deleted) {
                baseResponseDTO.setStatus(HttpStatus.INTERNAL_SERVER_ERROR.value());
                baseResponseDTO.setMessage("Failed to delete post with id " + deletePostRequestDTO.getId() + " : Post not found.");
                baseResponseDTO.setTimestamp(new Date());
                baseResponseDTO.setData(null);
                return new ResponseEntity<>(baseResponseDTO, HttpStatus.INTERNAL_SERVER_ERROR);
            }
            baseResponseDTO.setStatus(HttpStatus.OK.value());
            baseResponseDTO.setMessage("Post with id " + deletePostRequestDTO.getId() + " deleted successfully");
            baseResponseDTO.setTimestamp(new Date());
            baseResponseDTO.setData(null);
            return new ResponseEntity<>(baseResponseDTO, HttpStatus.OK);
        } catch (SecurityException ex) {
            baseResponseDTO.setStatus(HttpStatus.INTERNAL_SERVER_ERROR.value());
            baseResponseDTO.setMessage("Failed to delete post with id " + deletePostRequestDTO.getId() + ": You are not authorized to delete this post");
            baseResponseDTO.setTimestamp(new Date());
            baseResponseDTO.setData(null);
            return new ResponseEntity<>(baseResponseDTO, HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    @PostMapping(LIKE_POST)
    public ResponseEntity<BaseResponseDTO<Void>> likePost(
            @Valid @RequestBody LikePostRequestDTO likePostRequestDTO,
            BindingResult bindingResult) {

        var baseResponseDTO = new BaseResponseDTO<Void>();

        if (bindingResult.hasFieldErrors()) {
            StringBuilder errorMessages = new StringBuilder();
            for (FieldError error : bindingResult.getFieldErrors()) {
                errorMessages.append(error.getDefaultMessage()).append("; ");
            }
            baseResponseDTO.setStatus(HttpStatus.BAD_REQUEST.value());
            baseResponseDTO.setMessage(errorMessages.toString());
            baseResponseDTO.setTimestamp(new Date());
            baseResponseDTO.setData(null);
            return new ResponseEntity<>(baseResponseDTO, HttpStatus.BAD_REQUEST);
        }

        boolean liked = postRestService.likePost(likePostRequestDTO);

        if (!liked) {
            baseResponseDTO.setStatus(HttpStatus.INTERNAL_SERVER_ERROR.value());
            baseResponseDTO.setMessage("Failed to like post: post not found");
            baseResponseDTO.setTimestamp(new Date());
            baseResponseDTO.setData(null);
            return new ResponseEntity<>(baseResponseDTO, HttpStatus.INTERNAL_SERVER_ERROR);
        }

        baseResponseDTO.setStatus(HttpStatus.OK.value());
        baseResponseDTO.setMessage("Post like successfully");
        baseResponseDTO.setTimestamp(new Date());
        baseResponseDTO.setData(null);
        return new ResponseEntity<>(baseResponseDTO, HttpStatus.OK);
    }


    @GetMapping(RANDOM_ENDPOINT)
    public ResponseEntity<?> random() {
        Random random = new Random();
        var theBoolean = random.nextBoolean();
        if (theBoolean) {
            return ResponseEntity.ok().build();
        }
        return ResponseEntity.badRequest().build();
    }

    
}
