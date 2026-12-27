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
}