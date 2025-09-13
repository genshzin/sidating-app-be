package io.nasha.sidating_app_be.controller;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders;
import org.springframework.test.web.servlet.result.MockMvcResultMatchers;

import java.util.UUID;

@WebMvcTest(UserProfileController.class)
class UserProfileControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private UserProfileController controller;

    private UUID existingId;
    private UUID fakeId = UUID.randomUUID();

    @BeforeEach
    void setUp() {
        existingId = controller.getAllProfiles().get(0).getId();
    }

    @Test
    void testGetAllProfiles() throws Exception {
        mockMvc.perform(MockMvcRequestBuilders.get("/profile"))
            .andExpect(MockMvcResultMatchers.status().isOk())
            .andExpect(MockMvcResultMatchers.view().name("profile/view-all"))
            .andExpect(MockMvcResultMatchers.model().attributeExists("userProfiles"));
    }

    @Test
    void testGetProfileByIdFound() throws Exception {
        mockMvc.perform(MockMvcRequestBuilders.get("/profile/" + existingId))
            .andExpect(MockMvcResultMatchers.status().isOk())
            .andExpect(MockMvcResultMatchers.view().name("profile/detail"))
            .andExpect(MockMvcResultMatchers.model().attributeExists("userProfile"));
    }

    @Test
    void testGetProfileByIdNotFound() throws Exception {
        mockMvc.perform(MockMvcRequestBuilders.get("/profile/" + fakeId))
            .andExpect(MockMvcResultMatchers.status().isOk())
            .andExpect(MockMvcResultMatchers.view().name("error/404"))
            .andExpect(MockMvcResultMatchers.model().attributeExists("message"));
    }

    @Test
    void testFormCreateProfile() throws Exception {
        mockMvc.perform(MockMvcRequestBuilders.get("/profile/create"))
            .andExpect(MockMvcResultMatchers.status().isOk())
            .andExpect(MockMvcResultMatchers.view().name("profile/form"))
            .andExpect(MockMvcResultMatchers.model().attributeExists("userProfile"))
            .andExpect(MockMvcResultMatchers.model().attribute("isEdit", false));
    }

    @Test
    void testCreateProfile() throws Exception {
        mockMvc.perform(MockMvcRequestBuilders.post("/profile/create")
                .param("name", "Test User")
                .param("nickname", "TestNick")
                .param("email", "test@example.com")
                .param("phoneNumber", "0811223344")
                .param("birthdate", "2000-01-01"))
            .andExpect(MockMvcResultMatchers.status().is3xxRedirection())
            .andExpect(MockMvcResultMatchers.redirectedUrl("/profile"));
    }

    @Test
    void testFormEditProfileFound() throws Exception {
        mockMvc.perform(MockMvcRequestBuilders.get("/profile/update/" + existingId))
            .andExpect(MockMvcResultMatchers.status().isOk())
            .andExpect(MockMvcResultMatchers.view().name("profile/form"))
            .andExpect(MockMvcResultMatchers.model().attribute("isEdit", true))
            .andExpect(MockMvcResultMatchers.model().attributeExists("profileId"));
    }

    @Test
    void testFormEditProfileNotFound() throws Exception {
        mockMvc.perform(MockMvcRequestBuilders.get("/profile/update/" + fakeId))
            .andExpect(MockMvcResultMatchers.status().isOk())
            .andExpect(MockMvcResultMatchers.view().name("error/404"))
            .andExpect(MockMvcResultMatchers.model().attributeExists("message"));
    }

    @Test
    void testUpdateProfileFound() throws Exception {
        mockMvc.perform(MockMvcRequestBuilders.put("/profile/update/" + existingId)
                .param("name", "Updated User")
                .param("nickname", "UpdatedNick")
                .param("email", "updated@example.com")
                .param("phoneNumber", "0811223344")
                .param("birthdate", "1999-12-31"))
            .andExpect(MockMvcResultMatchers.status().is3xxRedirection())
            .andExpect(MockMvcResultMatchers.redirectedUrl("/profile"));
    }

    @Test
    void testUpdateProfileNotFound() throws Exception {
        mockMvc.perform(MockMvcRequestBuilders.put("/profile/update/" + fakeId)
                .param("name", "None")
                .param("nickname", "None")
                .param("email", "none@example.com")
                .param("phoneNumber", "00000000")
                .param("birthdate", "1990-01-01"))
            .andExpect(MockMvcResultMatchers.status().is3xxRedirection())
            .andExpect(MockMvcResultMatchers.redirectedUrl("/profile"));
    }

    @Test
    void testDeleteProfileFound() throws Exception {
        mockMvc.perform(MockMvcRequestBuilders.delete("/profile/delete/" + existingId))
            .andExpect(MockMvcResultMatchers.status().is3xxRedirection())
            .andExpect(MockMvcResultMatchers.redirectedUrl("/profile"));
    }

    @Test
    void testDeleteProfileNotFound() throws Exception {
        mockMvc.perform(MockMvcRequestBuilders.delete("/profile/delete/" + fakeId))
            .andExpect(MockMvcResultMatchers.status().is3xxRedirection())
            .andExpect(MockMvcResultMatchers.redirectedUrl("/profile"));
    }
}
