package com.mitra.question;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.time.Instant;

@Entity
@Table(name = "questions")
public class Question {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 200)
    private String title;

    @Column(nullable = false, length = 5000)
    private String body;

    @Column(nullable = false, length = 500)
    private String tags;

    @Column(nullable = false)
    private String author;

    @Column(nullable = false)
    private Instant createdAt = Instant.now();

    private int votes;
    private int views;

    public Question() {}

    public Question(String title, String body, String tags, String author) {
        this.title = title;
        this.body = body;
        this.tags = tags;
        this.author = author;
    }

    public Long getId() { return id; }
    public String getTitle() { return title; }
    public String getBody() { return body; }
    public String getTags() { return tags; }
    public String getAuthor() { return author; }
    public Instant getCreatedAt() { return createdAt; }
    public int getVotes() { return votes; }
    public int getViews() { return views; }

    public void addVote() { votes++; }
    public void addView() { views++; }
}
