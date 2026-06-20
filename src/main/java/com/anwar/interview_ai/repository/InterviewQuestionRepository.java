package com.anwar.interview_ai.repository;

import com.anwar.interview_ai.entity.InterviewQuestion;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface InterviewQuestionRepository
        extends JpaRepository<InterviewQuestion, Long> {
    List<InterviewQuestion> findByresumeId(Long resumeId);

}
