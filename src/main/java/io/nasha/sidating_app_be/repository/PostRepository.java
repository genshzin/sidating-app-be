package io.nasha.sidating_app_be.repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import io.nasha.sidating_app_be.model.Post;

@Repository
public interface PostRepository extends JpaRepository<Post, UUID> {

    List<Post> findByUserProfileId(UUID userId);

    List<Post> findByCreatedAtBetween(LocalDateTime startOfDay, LocalDateTime endOfDay);

    List<Post> findByUserProfileIdAndCreatedAtBetween(UUID userId, LocalDateTime startOfDay, LocalDateTime endOfDay);
}
