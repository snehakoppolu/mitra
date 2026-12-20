package com.mitra;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import com.mitra.post.Post;
import com.mitra.post.PostRepository;
import com.mitra.question.Answer;
import com.mitra.question.AnswerRepository;
import com.mitra.question.Question;
import com.mitra.question.QuestionRepository;

@SpringBootApplication
public class MitraApplication {
    public static void main(String[] args) {
        SpringApplication.run(MitraApplication.class, args);
    }

    @Bean
    CommandLineRunner seedInitialData(PostRepository repository, QuestionRepository questions, AnswerRepository answers) {
        return args -> {
            if (repository.count() == 0) {
                repository.save(new Post("Aarav", "@aarav", "A", "coral",
                    "Found the coziest little cafe for our catch-up this weekend."));
                repository.save(new Post("Maya", "@maya", "M", "violet",
                    "Everyone showed up for the park cleanup! Mitra makes planning feel easy."));
            }
            if (questions.count() == 0) {
                Question vue = questions.save(new Question(
                    "How should I structure a Vue 3 app as it grows?",
                    "I am building a community app with Vue 3. What is a clean way to organize components, API calls, and shared state as more features are added?",
                    "vue,architecture,javascript", "Aarav"
                ));
                Question spring = questions.save(new Question(
                    "What is the best way to handle validation errors in Spring Boot?",
                    "I want API clients to receive clear, consistent validation messages when a request body is invalid. How do you usually structure this?",
                    "spring-boot,java,api", "Maya"
                ));
                questions.save(new Question(
                    "How can I keep a local H2 database between application restarts?",
                    "I am using Spring Boot with H2 for development. What configuration makes the database file-backed instead of in-memory?",
                    "spring-boot,h2,database", "Rohan"
                ));
                answers.save(new Answer(vue, "Leena",
                    "Keep views focused on presentation, move API access into a small service module, and extract shared state into composables only when it is genuinely shared."));
                answers.save(new Answer(spring, "Aarav",
                    "Use Jakarta Bean Validation on request records and a @RestControllerAdvice to map validation failures into one predictable error response."));
            }
        };
    }
}
