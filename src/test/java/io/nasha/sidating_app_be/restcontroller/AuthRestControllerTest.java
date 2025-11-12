package io.nasha.sidating_app_be.restcontroller;

import com.fasterxml.jackson.databind.ObjectMapper;
import io.nasha.sidating_app_be.model.Role;
import io.nasha.sidating_app_be.model.UserProfile;
import io.nasha.sidating_app_be.repository.UserProfileRepository;
import io.nasha.sidating_app_be.restdto.request.security.LoginJwtRequestDTO;
import io.nasha.sidating_app_be.security.jwt.JwtUtils;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.test.web.servlet.MockMvc;

import java.util.UUID;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc(addFilters = false)
class AuthRestControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private AuthenticationManager authenticationManager;

    @MockBean
    private UserProfileRepository userProfileRepository;

    @MockBean
    private JwtUtils jwtUtils;

    @Autowired
    private ObjectMapper objectMapper;

    private LoginJwtRequestDTO loginRequestDTO;
    private UserProfile userProfile;
    private Role role;
    private String token;

    @BeforeEach
    void setUp() {
        loginRequestDTO = new LoginJwtRequestDTO();
        loginRequestDTO.setUsername("testuser");
        loginRequestDTO.setPassword("password");

        role = new Role();
        role.setRoleName("USER");

        userProfile = new UserProfile();
        userProfile.setId(UUID.randomUUID());
        userProfile.setUsername("testuser");
        userProfile.setEmail("test@example.com");
        userProfile.setName("Test User");
        userProfile.setNickname("tester");
        userProfile.setRole(role);

        token = "mocked.jwt.token";
    }

    @Test
    void testLoginSuccess() throws Exception {
        when(authenticationManager.authenticate(any())).thenReturn(null);
        when(userProfileRepository.findByUsername(eq("testuser"))).thenReturn(userProfile);
        when(jwtUtils.generateJwtToken(any(), any(), any(), any(), any())).thenReturn(token);

        mockMvc.perform(post("/api/auth/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(loginRequestDTO)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value(200))
                .andExpect(jsonPath("$.message").value("Login Berhasil"))
                .andExpect(jsonPath("$.data.token").value(token))
                .andExpect(jsonPath("$.data.username").value("testuser"));

        verify(authenticationManager).authenticate(any());
        verify(userProfileRepository).findByUsername("testuser");
        verify(jwtUtils).generateJwtToken(any(), any(), any(), any(), any());
    }

    @Test
    void testLoginBadCredentials() throws Exception {
        when(authenticationManager.authenticate(any())).thenThrow(new BadCredentialsException("Bad credentials"));

        mockMvc.perform(post("/api/auth/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(loginRequestDTO)))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.status").value(401))
                .andExpect(jsonPath("$.message").value("Username atau Password salah!"))
                .andExpect(jsonPath("$.data").doesNotExist());

        verify(authenticationManager).authenticate(any());
        verify(userProfileRepository, never()).findByUsername(any());
        verify(jwtUtils, never()).generateJwtToken(any(), any(), any(), any(), any());
    }
}
