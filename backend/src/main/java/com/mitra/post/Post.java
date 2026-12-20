package com.mitra.post;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.time.Instant;

@Entity
@Table(name = "posts")
public class Post {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String name;
    private String handle;
    private String initials;
    private String color;
    private String text;
    private Instant createdAt = Instant.now();

    public Post() {}

    public Post(String name, String handle, String initials, String color, String text) {
        this.name = name;
        this.handle = handle;
        this.initials = initials;
        this.color = color;
        this.text = text;
    }

    public Long getId() { return id; }
    public String getName() { return name; }
    public String getHandle() { return handle; }
    public String getInitials() { return initials; }
    public String getColor() { return color; }
    public String getText() { return text; }
    public Instant getCreatedAt() { return createdAt; }
}
