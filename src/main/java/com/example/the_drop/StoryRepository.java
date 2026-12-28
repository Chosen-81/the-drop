package com.example.the_drop;

import org.springframework.data.jpa.repository.JpaRepository;

public interface StoryRepository extends JpaRepository<Story, Long> {
    java.util.List<Story> findByExpiresAtAfterOrderByCreatedAtDesc(java.time.Instant now);
}