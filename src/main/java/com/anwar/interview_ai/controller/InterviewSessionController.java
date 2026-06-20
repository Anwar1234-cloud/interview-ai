package com.anwar.interview_ai.controller;


import com.anwar.interview_ai.dto.AnswerRequest;
import com.anwar.interview_ai.entity.Answer;
import com.anwar.interview_ai.entity.InterviewSession;
import com.anwar.interview_ai.service.InterviewSessionService;
import lombok.RequiredArgsConstructor;
import org.apache.coyote.Response;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/session")
@RequiredArgsConstructor
public class InterviewSessionController {
    private final InterviewSessionService sessionService;

    @PostMapping("/start/{resumeId}")
    public ResponseEntity<InterviewSession> startSession(
            @PathVariable Long resumeId
    ){
        return ResponseEntity.ok(
                sessionService.startSession(resumeId)
        );
    }

    @PostMapping("/{sessionId}/answer")
    public ResponseEntity<Answer> submitAnswer(
            @PathVariable Long sessionId,
            @RequestBody AnswerRequest request
            ){
        return ResponseEntity.ok(
                sessionService.submitAnswer(
                        sessionId,
                        request.getQuestionId(),
                        request.getAnswerText()
                )
        );
    }

    @PostMapping("/{sessionId}/complete")
    public ResponseEntity<InterviewSession> completeSession(
            @PathVariable Long sessionId
    ){
        return ResponseEntity.ok(
                sessionService.completeSession(sessionId)
        );
    }

    @GetMapping("/{sessionId}/answers")
    public ResponseEntity<List<Answer>> getAnswers(
            @PathVariable Long sessionId
    ){
        return ResponseEntity.ok(
                sessionService.getSessionAnswers(sessionId)
        );
    }
}
