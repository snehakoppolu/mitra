package com.mitra.api;

import java.util.List;
import java.util.Map;

import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api")
@CrossOrigin(origins = {"http://localhost:5173", "http://127.0.0.1:5173"})
public class CommunityController {

    @GetMapping("/health")
    public Map<String, String> health() {
        return Map.of("status", "ok", "service", "mitra-backend");
    }

    @GetMapping("/posts")
    public List<Map<String, Object>> posts() {
        return List.of(
            Map.of(
                "name", "Aarav",
                "handle", "@aarav",
                "time", "12m",
                "initials", "A",
                "color", "coral",
                "text", "Found the coziest little cafe for our catch-up this weekend."
            ),
            Map.of(
                "name", "Maya",
                "handle", "@maya",
                "time", "28m",
                "initials", "M",
                "color", "violet",
                "text", "Everyone showed up for the park cleanup! Mitra makes planning feel easy."
            )
        );
    }
}
