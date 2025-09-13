package io.nasha.sidating_app_be.controller;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders;
import org.springframework.test.web.servlet.result.MockMvcResultMatchers;

import java.util.UUID;

@WebMvcTest({PostController.class, UserProfileController.class})
public class PostControllerTest {
    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private PostController postController;

    @Autowired
    private UserProfileController userProfileController;

    private UUID existingPostId;
    private UUID existingUserId;
    private final UUID fakeId = UUID.randomUUID();

    @BeforeEach
    void setUp() {
        existingPostId = postController.getAllPosts().get(0).getId();
        existingUserId = userProfileController.getAllProfiles().get(0).getId();
    }

    @Test
    void testGetAllPosts() throws Exception {
        mockMvc.perform(MockMvcRequestBuilders.get("/posts"))
                .andExpect(MockMvcResultMatchers.status().isOk())
                .andExpect(MockMvcResultMatchers.view().name("posts/view-all"))
                .andExpect(MockMvcResultMatchers.model().attributeExists("posts"));
    }

    @Test
    void testGetPostByIdFound() throws Exception {
        mockMvc.perform(MockMvcRequestBuilders.get("/posts/" + existingPostId))
                .andExpect(MockMvcResultMatchers.status().isOk())
                .andExpect(MockMvcResultMatchers.view().name("posts/detail"))
                .andExpect(MockMvcResultMatchers.model().attributeExists("post"));
    }

    @Test
    void testGetPostByIdNotFound() throws Exception {
        mockMvc.perform(MockMvcRequestBuilders.get("/posts/" + fakeId))
                .andExpect(MockMvcResultMatchers.status().isOk())
                .andExpect(MockMvcResultMatchers.view().name("error/404"))
                .andExpect(MockMvcResultMatchers.model().attributeExists("message"));
    }

    @Test
    void testShowCreateForm() throws Exception {
        mockMvc.perform(MockMvcRequestBuilders.get("/posts/create"))
                .andExpect(MockMvcResultMatchers.status().isOk())
                .andExpect(MockMvcResultMatchers.view().name("posts/form"))
                .andExpect(MockMvcResultMatchers.model().attributeExists("post"))
                .andExpect(MockMvcResultMatchers.model().attribute("isEdit", false));
    }

    @Test
    void testCreatePost() throws Exception {
        mockMvc.perform(MockMvcRequestBuilders.post("/posts/create")
                        .param("userProfileId", existingUserId.toString())
                        .param("caption", "Test caption")
                        .param("imageUrl", "http://google.com/image.jpg"))
                .andExpect(MockMvcResultMatchers.status().is3xxRedirection())
                .andExpect(MockMvcResultMatchers.redirectedUrl("/posts"));
    }

    @Test
    void testCreatePostUserNotFound() throws Exception {
        mockMvc.perform(MockMvcRequestBuilders.post("/posts/create")
                        .param("userProfileId", fakeId.toString())
                        .param("caption", "Test caption 2")
                        .param("imageUrl", "http://google.com/test.jpg"))
                .andExpect(MockMvcResultMatchers.status().is3xxRedirection())
                .andExpect(MockMvcResultMatchers.redirectedUrl("/posts"))
                .andExpect(MockMvcResultMatchers.flash().attribute("errorMessage", "Could not create post: User not found."));
    }

    @Test
    void testGetAllPostsFilteredAndSorted() throws Exception {
        // Test filtering by user
        mockMvc.perform(MockMvcRequestBuilders.get("/posts")
                        .param("userId", existingUserId.toString()))
                .andExpect(MockMvcResultMatchers.status().isOk())
                .andExpect(MockMvcResultMatchers.model().attributeExists("posts"))
                .andExpect(MockMvcResultMatchers.model().attribute("selectedUserId", existingUserId));

        mockMvc.perform(MockMvcRequestBuilders.get("/posts")
                        .param("sort", "Oldest First"))
                .andExpect(MockMvcResultMatchers.status().isOk())
                .andExpect(MockMvcResultMatchers.model().attributeExists("posts"))
                .andExpect(MockMvcResultMatchers.model().attribute("selectedSort", "Oldest First"));

        mockMvc.perform(MockMvcRequestBuilders.get("/posts")
                        .param("sort", "Newest First"))
                .andExpect(MockMvcResultMatchers.status().isOk())
                .andExpect(MockMvcResultMatchers.model().attributeExists("posts"))
                .andExpect(MockMvcResultMatchers.model().attribute("selectedSort", "Newest First"));
    }

    @Test
    void testShowUpdateFormFound() throws Exception {
        mockMvc.perform(MockMvcRequestBuilders.get("/posts/update/" + existingPostId))
                .andExpect(MockMvcResultMatchers.status().isOk())
                .andExpect(MockMvcResultMatchers.view().name("posts/form"))
                .andExpect(MockMvcResultMatchers.model().attribute("isEdit", true))
                .andExpect(MockMvcResultMatchers.model().attributeExists("post"));
    }

    @Test
    void testShowUpdateFormNotFound() throws Exception {
        mockMvc.perform(MockMvcRequestBuilders.get("/posts/update/" + fakeId))
                .andExpect(MockMvcResultMatchers.status().isOk())
                .andExpect(MockMvcResultMatchers.view().name("error/404"))
                .andExpect(MockMvcResultMatchers.model().attributeExists("message"));
    }

    @Test
    void testUpdatePostFound() throws Exception {
        mockMvc.perform(MockMvcRequestBuilders.put("/posts/update/" + existingPostId)
                        .param("caption", "Update caption")
                        .param("imageUrl", "http://google.com/test.jpg"))
                .andExpect(MockMvcResultMatchers.status().is3xxRedirection())
                .andExpect(MockMvcResultMatchers.redirectedUrl("/posts"));
    }

    @Test
    void testUpdatePostNotFound() throws Exception {
        mockMvc.perform(MockMvcRequestBuilders.put("/posts/update/" + fakeId)
                        .param("caption", "Update caption 2")
                        .param("imageUrl", "http://google.com/test.jpg"))
                .andExpect(MockMvcResultMatchers.status().isOk())
                .andExpect(MockMvcResultMatchers.view().name("error/404"));
    }

    @Test
    void testDeletePostFound() throws Exception {
        mockMvc.perform(MockMvcRequestBuilders.delete("/posts/delete/" + existingPostId))
                .andExpect(MockMvcResultMatchers.status().is3xxRedirection())
                .andExpect(MockMvcResultMatchers.redirectedUrl("/posts"));
    }

    @Test
    void testDeletePostNotFound() throws Exception {
        mockMvc.perform(MockMvcRequestBuilders.delete("/posts/delete/" + fakeId))
                .andExpect(MockMvcResultMatchers.status().is3xxRedirection())
                .andExpect(MockMvcResultMatchers.redirectedUrl("/posts"));
    }
}
