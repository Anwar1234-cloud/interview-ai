package com.anwar.interview_ai.service;

import com.anwar.interview_ai.entity.*;
import com.anwar.interview_ai.repository.*;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class InterviewSessionService {

    private final InterviewSessionRepository sessionRepository;
    private final AnswerRepository answerRepository;
    private final InterviewQuestionRepository questionRepository;
    private final ResumeRepository resumeRepository;
    private final GeminiService geminiService;


    public InterviewSession startSession(Long resumeId) {

        Resume resume = resumeRepository
                .findById(resumeId)
                .orElseThrow(() ->
                        new RuntimeException("Resume not found: " + resumeId));

        InterviewSession session = InterviewSession.builder()
                .resume(resume)
                .startTime(LocalDateTime.now())
                .status(SessionStatus.IN_PROGRESS)
                .build();

        return sessionRepository.save(session);
    }


    public Answer submitAnswer(
            Long sessionId,
            Long questionId,
            String answerText
    ) {

        InterviewSession session = sessionRepository
                .findById(sessionId)
                .orElseThrow(() ->
                        new RuntimeException("Session not found: " + sessionId));

        InterviewQuestion question = questionRepository
                .findById(questionId)
                .orElseThrow(() ->
                        new RuntimeException("Question not found: " + questionId));


        String evaluationJson = geminiService
                .evaluateAnswer(question.getQuestion(), answerText);


        int score = 0;
        String feedback = "";

        try {
            ObjectMapper mapper = new ObjectMapper();

            String cleaned = evaluationJson
                    .replace("```json", "")
                    .replace("```", "")
                    .trim();

            JsonNode node = mapper.readTree(cleaned);
            score = node.get("score").asInt();
            feedback = node.get("feedback").asText();

        } catch (Exception e) {
            e.printStackTrace();
        }

        Answer answer = Answer.builder()
                .session(session)
                .question(question)
                .answerText(answerText)
                .aiFeedback(feedback)
                .aiScore(score)
                .answeredAt(LocalDateTime.now())
                .build();

        return answerRepository.save(answer);
    }


    public InterviewSession completeSession(Long sessionId) {

        InterviewSession session = sessionRepository
                .findById(sessionId)
                .orElseThrow(() ->
                        new RuntimeException("Session not found: " + sessionId));

        List<Answer> answers =
                answerRepository.findBySessionId(sessionId);


        int totalScore = answers.stream()
                .mapToInt(Answer::getAiScore)
                .sum();

        int finalScore = answers.isEmpty()
                ? 0
                : totalScore / answers.size();

        session.setScore(finalScore);
        session.setEndTime(LocalDateTime.now());
        session.setStatus(SessionStatus.COMPLETED);

        return sessionRepository.save(session);
    }


    public List<Answer> getSessionAnswers(Long sessionId) {
        return answerRepository.findBySessionId(sessionId);
    }
}
