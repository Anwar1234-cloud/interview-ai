package com.anwar.interview_ai.controller;


import com.anwar.interview_ai.entity.InterviewQuestion;
import com.anwar.interview_ai.repository.InterviewQuestionRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/interview")
@RequiredArgsConstructor
public class InterviewQuestionController {

    private final InterviewQuestionRepository questionRepository;

    @GetMapping("/questions/{resumeId}")
    public List<InterviewQuestion> getQuestions(@PathVariable Long resumeId){
        return questionRepository.findByresumeId(resumeId);
    }
}
