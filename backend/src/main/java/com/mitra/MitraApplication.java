package com.mitra;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import com.mitra.post.Post;
import com.mitra.post.PostRepository;

@SpringBootApplication
public class MitraApplication {
    public static void main(String[] args) {
        SpringApplication.run(MitraApplication.class, args);
    }

    @Bean
    CommandLineRunner seedPosts(PostRepository repository) {
        return args -> {
            if (repository.count() == 0) {
                repository.save(new Post("Aarav", "@aarav", "A", "coral",
                    "Found the coziest little cafe for our catch-up this weekend."));
                repository.save(new Post("Maya", "@maya", "M", "violet",
                    "Everyone showed up for the park cleanup! Mitra makes planning feel easy."));
            }
        };
    }
}
