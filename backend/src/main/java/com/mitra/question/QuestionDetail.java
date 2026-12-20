package com.mitra.question;

import java.util.List;

public record QuestionDetail(
    QuestionSummary question,
    List<AnswerView> answers,
    List<QuestionSummary> related
) {}
