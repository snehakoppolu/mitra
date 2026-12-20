package com.mitra.question;

import java.time.Instant;
import java.util.List;

public record QuestionSummary(
    Long id,
    String title,
    String body,
    List<String> tags,
    String author,
    Instant createdAt,
    int votes,
    int views,
    long answerCount
) {}
