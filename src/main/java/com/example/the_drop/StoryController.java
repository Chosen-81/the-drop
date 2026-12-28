package com.example.the_drop;

import java.io.IOException;
import java.nio.file.*;
import java.util.*;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;
import java.nio.charset.StandardCharsets;
import org.springframework.core.io.FileSystemResource;
import org.springframework.core.io.Resource;

@RestController
public class StoryController {

    private final StoryRepository stories;

    public StoryController(StoryRepository stories) {
        this.stories = stories;
    }

    @PostMapping(value = "/stories", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public String upload(@RequestParam MultipartFile file,
                         @RequestParam String headline,
                         @RequestParam String section,
                         @RequestParam String note,
                         @RequestParam int hours,
                         @SessionAttribute(name = "username", required = false) String username)
            throws IOException {

        if (username == null) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED);
        }

        String fileName = Objects.requireNonNullElse(file.getOriginalFilename(), "");
        String ext = fileName.substring(fileName.lastIndexOf('.') + 1).toLowerCase();

        if (file.isEmpty() || headline.isBlank()
                || headline.length() > 255 || note.length() > 255 || fileName.length() > 255
                || !List.of("pdf", "png", "jpg", "jpeg").contains(ext)
                || !List.of("Notes", "Photos", "Misc").contains(section)
                || !List.of(1, 24, 72, 168).contains(hours)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST);
        }

        String storedName = UUID.randomUUID() + "." + ext; // never trust their file name
        Path folder = Path.of("uploads");
        Files.createDirectories(folder);
        file.transferTo(folder.resolve(storedName));

        stories.save(new Story(headline, section, note, username, fileName, storedName, hours));
        return "Story published";
    }

    @GetMapping("/stories")
    public List<Story.View> frontPage() {
        return stories.findByExpiresAtAfterOrderByCreatedAtDesc(java.time.Instant.now()).stream().map(Story::toView).toList();
    }

    @GetMapping("/stories/{id}/download")
    public ResponseEntity<Resource> download(@PathVariable Long id) {
        Story story = stories.findById(id).orElse(null);
        if (story == null || story.isExpired()) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND);
        }

        story.countDownload();
        stories.save(story);

        ContentDisposition header = ContentDisposition.attachment()
                .filename(story.getFileName(), StandardCharsets.UTF_8)
                .build();

        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, header.toString())
                .contentType(MediaType.APPLICATION_OCTET_STREAM)
                .body(new FileSystemResource(Path.of("uploads", story.getStoredName())));
    }
}