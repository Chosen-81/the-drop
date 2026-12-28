package com.example.the_drop;

import jakarta.persistence.*;
import java.time.Instant;

@Entity
@Table(name = "stories")
public class Story {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String headline;
    private String author;      // uploader's username
    private String storedName;  // file's name on disk
    private Instant createdAt;
    private Instant expiresAt;  // when it disappears
    private int downloadCount;
    private String section;
    private String note;
    private String fileName;

    protected Story() {}

    public Story(String headline, String section, String note, String author, String fileName, String storedName, int hours) {
        this.headline = headline;
        this.section = section;
        this.note = note;
        this.author = author;
        this.fileName = fileName;
        this.storedName = storedName;
        this.createdAt = Instant.now();
        this.expiresAt = createdAt.plusSeconds(hours * 3600L);
    }

    public record View(Long id, String headline, String section, String note, String author, Instant expiresAt, int downloadCount) {}

    public View toView() {
        return new View(id, headline, section, note, author, expiresAt, downloadCount);
    }

    public String getStoredName() { return storedName; }
    public String getFileName() { return fileName; }

    public boolean isExpired() {
        return expiresAt.isBefore(Instant.now());
    }

    public void countDownload() {
        downloadCount++;
    }
}