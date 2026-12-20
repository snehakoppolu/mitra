package com.mitra.question;

import java.util.List;

public record CreateQuestionRequest(String title, String body, List<String> tags) {}
