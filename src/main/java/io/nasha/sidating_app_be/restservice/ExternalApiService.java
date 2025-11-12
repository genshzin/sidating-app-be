package io.nasha.sidating_app_be.restservice;

import io.nasha.sidating_app_be.restdto.external.BaseResponseDTO;
import io.nasha.sidating_app_be.restdto.external.PostDTO;
import io.nasha.sidating_app_be.restdto.external.UserProfileDTO;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import java.util.UUID;

@Service
public class ExternalApiService {

    @Autowired
    private RestTemplate restTemplate;

    @Value("${external.sidating-app-be-url}")
    private String be1Url;

    private HttpHeaders createHeaders() {
        HttpHeaders headers = new HttpHeaders();

        ServletRequestAttributes attributes = (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
        if (attributes != null) {
            HttpServletRequest request = attributes.getRequest();
            String authHeader = request.getHeader("Authorization");
            if (authHeader != null && authHeader.startsWith("Bearer ")) {
                headers.set("Authorization", authHeader);
            } else {
                // no Authorization header present
            }
        } else {
            System.err.println("No request context available");
        }

        return headers;
    }

    public UserProfileDTO getUserProfile(UUID userId) {
        try {
            String url = be1Url + "/api/profile/" + userId;
            HttpEntity<?> entity = new HttpEntity<>(createHeaders());

            // calling external BE1 API

            ResponseEntity<BaseResponseDTO<UserProfileDTO>> response = restTemplate.exchange(
                url,
                HttpMethod.GET,
                entity,
                new ParameterizedTypeReference<BaseResponseDTO<UserProfileDTO>>() {}
            );

            // response received from BE1

            if (response.getBody() != null && response.getBody().getData() != null) {
                return response.getBody().getData();
            }

            // response had no user profile
            return null;
        } catch (Exception e) {
            // error fetching user profile from BE1
            return null;
        }
    }

    public PostDTO getPost(UUID postId) {
        try {
            String url = be1Url + "/api/posts/" + postId;
            HttpEntity<?> entity = new HttpEntity<>(createHeaders());

            ResponseEntity<BaseResponseDTO<PostDTO>> response = restTemplate.exchange(
                url,
                HttpMethod.GET,
                entity,
                new ParameterizedTypeReference<BaseResponseDTO<PostDTO>>() {}
            );

            if (response.getBody() != null && response.getBody().getData() != null) {
                return response.getBody().getData();
            }

            return null;
        } catch (Exception e) {
            // error fetching post from BE1
            return null;
        }
    }
}
