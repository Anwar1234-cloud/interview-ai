package com.anwar.interview_ai.repository;

import com.anwar.interview_ai.entity.Question;
import org.springframework.data.jpa.repository.JpaRepository;

public interface QuestionRepository extends JpaRepository<Question,Long> {

}
