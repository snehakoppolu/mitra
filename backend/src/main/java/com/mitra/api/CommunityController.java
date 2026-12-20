package com.mitra.api;

import java.util.List;
import java.util.Map;

import com.mitra.post.CreatePostRequest;
import com.mitra.post.Post;
import com.mitra.post.PostRepository;
import com.mitra.question.Answer;
import com.mitra.question.AnswerRepository;
import com.mitra.question.AnswerView;
import com.mitra.question.CreateAnswerRequest;
import com.mitra.question.CreateQuestionRequest;
import com.mitra.question.Question;
import com.mitra.question.QuestionDetail;
import com.mitra.question.QuestionRepository;
import com.mitra.question.QuestionSummary;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/api")
@CrossOrigin(origins = {"http://localhost:5173", "http://127.0.0.1:5173"})
public class CommunityController {
    private final PostRepository posts;
    private final QuestionRepository questions;
    private final AnswerRepository answers;

    public CommunityController(PostRepository posts, QuestionRepository questions, AnswerRepository answers) {
        this.posts = posts;
        this.questions = questions;
        this.answers = answers;
    }

    @GetMapping("/health")
    public Map<String, String> health() {
        return Map.of("status", "ok", "service", "mitra-backend");
    }

    @GetMapping("/posts")
    public List<Map<String, Object>> posts() {
        return posts.findAllByOrderByCreatedAtDesc().stream()
            .map(post -> Map.<String, Object>of(
                "id", post.getId(),
                "name", post.getName(),
                "handle", post.getHandle(),
                "time", "now",
                "initials", post.getInitials(),
                "color", post.getColor(),
                "text", post.getText()
            ))
            .toList();
    }

    @PostMapping("/posts")
    public Map<String, Object> createPost(@RequestBody CreatePostRequest request) {
        if (request == null || request.text() == null || request.text().trim().isEmpty()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Post text is required");
        }

        Post post = posts.save(new Post("Sneha", "@sneha", "S", "coral", request.text().trim()));
        return Map.<String, Object>of(
            "id", post.getId(),
            "name", post.getName(),
            "handle", post.getHandle(),
            "time", "now",
            "initials", post.getInitials(),
            "color", post.getColor(),
            "text", post.getText()
        );
    }

    @GetMapping("/questions")
    public List<QuestionSummary> questions(@RequestParam(defaultValue = "recent") String sort) {
        List<Question> result = "votes".equals(sort)
            ? questions.findAllByOrderByVotesDescCreatedAtDesc()
            : questions.findAllByOrderByCreatedAtDesc();
        return result.stream().map(this::summary).toList();
    }

    @PostMapping("/questions")
    public QuestionSummary createQuestion(@RequestBody CreateQuestionRequest request) {
        if (request == null || request.title() == null || request.title().isBlank()
            || request.body() == null || request.body().isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Title and details are required");
        }
        if (request.title().length() > 200 || request.body().length() > 5000) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Title or details are too long");
        }
        List<String> tags = request.tags() == null ? List.of() : request.tags().stream()
            .map(String::trim)
            .filter(tag -> !tag.isEmpty())
            .distinct()
            .limit(5)
            .toList();
        if (tags.stream().anyMatch(tag -> tag.length() > 30)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Tags must be 30 characters or fewer");
        }
        String tagList = String.join(",", tags);
        return summary(questions.save(new Question(
            request.title().trim(), request.body().trim(), tagList, "Sneha"
        )));
    }

    @GetMapping("/questions/{id}")
    public QuestionDetail question(@PathVariable Long id) {
        Question question = findQuestion(id);
        question.addView();
        question = questions.save(question);
        List<AnswerView> answerList = answers.findAllByQuestion_IdOrderByCreatedAtAsc(id).stream()
            .map(answer -> new AnswerView(answer.getId(), answer.getAuthor(), answer.getBody(), answer.getCreatedAt()))
            .toList();
        List<String> tags = splitTags(question.getTags());
        List<QuestionSummary> related = questions.findAllByOrderByCreatedAtDesc().stream()
            .filter(other -> !other.getId().equals(id))
            .filter(other -> splitTags(other.getTags()).stream().anyMatch(tags::contains))
            .limit(4)
            .map(this::summary)
            .toList();
        return new QuestionDetail(summary(question), answerList, related);
    }

    @PutMapping("/questions/{id}/vote")
    public QuestionSummary vote(@PathVariable Long id) {
        Question question = findQuestion(id);
        question.addVote();
        return summary(questions.save(question));
    }

    @PostMapping("/questions/{id}/answers")
    public AnswerView answer(@PathVariable Long id, @RequestBody CreateAnswerRequest request) {
        if (request == null || request.body() == null || request.body().isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Answer text is required");
        }
        if (request.body().length() > 5000) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Answer is too long");
        }
        Question question = findQuestion(id);
        Answer saved = answers.save(new Answer(question, "Sneha", request.body().trim()));
        return new AnswerView(saved.getId(), saved.getAuthor(), saved.getBody(), saved.getCreatedAt());
    }

    private Question findQuestion(Long id) {
        return questions.findById(id)
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Question not found"));
    }

    private QuestionSummary summary(Question question) {
        return new QuestionSummary(
            question.getId(), question.getTitle(), question.getBody(), splitTags(question.getTags()),
            question.getAuthor(), question.getCreatedAt(), question.getVotes(), question.getViews(),
            answers.countByQuestion_Id(question.getId())
        );
    }

    private List<String> splitTags(String value) {
        if (value == null || value.isBlank()) return List.of();
        return List.of(value.split(","));
    }
}
