package com.anwar.interview_ai.entity;

import com.fasterxml.jackson.annotation.JsonBackReference;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "user_answers")
@Getter @Setter
@NoArgsConstructor @AllArgsConstructor
@Builder
public class Answer {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "session_id")
    @JsonBackReference
    private InterviewSession session;

    @ManyToOne
    @JoinColumn(name = "question_id")
    private InterviewQuestion question;

    @Column(columnDefinition = "TEXT")
    private String answerText;      // transcribed from voice

    @Column(columnDefinition = "TEXT")
    private String aiFeedback;      // Gemini evaluation

    private Integer aiScore;        // 0-10

    private LocalDateTime answeredAt;
}
