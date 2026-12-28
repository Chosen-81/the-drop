package com.example.the_drop;

import java.io.IOException;
import java.nio.file.*;
import java.time.Instant;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
public class CleanupJob {

    private final StoryRepository stories;

    public CleanupJob(StoryRepository stories) {
        this.stories = stories;
    }

    @Scheduled(fixedRate = 60000) // every 60,000 ms
    public void deleteExpired() throws IOException {
        for (Story story : stories.findByExpiresAtBefore(Instant.now())) {
            Files.deleteIfExists(Path.of("uploads", story.getStoredName()));
            stories.delete(story);
        }
    }
}