package com.mitra.question;

import java.time.Instant;

public record AnswerView(Long id, String author, String body, Instant createdAt) {}
