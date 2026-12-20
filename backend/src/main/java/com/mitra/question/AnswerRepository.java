package com.mitra.question;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface AnswerRepository extends JpaRepository<Answer, Long> {
    List<Answer> findAllByQuestion_IdOrderByCreatedAtAsc(Long questionId);
    long countByQuestion_Id(Long questionId);
}
