package io.nasha.sidating_app_be.repository;

import java.util.List;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import io.nasha.sidating_app_be.model.UserProfile;

@Repository
public interface UserProfileRepository extends JpaRepository<UserProfile, UUID> {
    List<UserProfile> findByNameContainingIgnoreCase(String name);
    UserProfile findByUsername(String username);
}
