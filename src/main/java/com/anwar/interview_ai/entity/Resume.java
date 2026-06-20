package com.anwar.interview_ai.entity;

import com.fasterxml.jackson.annotation.JsonManagedReference;
import jakarta.persistence.*;
import lombok.*;

import java.util.List;

@Entity
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Resume {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String fileName;
    private String filePath;
    private String skills;
    private String experience;

    @Column(columnDefinition = "LONGTEXT")
    private String aiQuestions;

    @Column(columnDefinition = "LONGTEXT")
    private String resumeText;

    @OneToOne
    private User user;

    @OneToMany(mappedBy = "resume",
    cascade = CascadeType.ALL)
    @JsonManagedReference
    private List<InterviewQuestion> questions;

    @OneToMany(mappedBy = "resume",
    cascade = CascadeType.ALL)
    @JsonManagedReference
    private List<InterviewSession> sessions;
}
