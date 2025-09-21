package io.nasha.sidating_app_be.repository;

import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import io.nasha.sidating_app_be.model.Post;

@Repository
public interface PostRepository extends JpaRepository<Post, UUID> {
}
