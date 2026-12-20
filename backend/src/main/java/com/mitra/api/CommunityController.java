package com.mitra.api;

import java.util.List;
import java.util.Map;

import com.mitra.post.CreatePostRequest;
import com.mitra.post.Post;
import com.mitra.post.PostRepository;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/api")
@CrossOrigin(origins = {"http://localhost:5173", "http://127.0.0.1:5173"})
public class CommunityController {
    private final PostRepository posts;

    public CommunityController(PostRepository posts) {
        this.posts = posts;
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
}
