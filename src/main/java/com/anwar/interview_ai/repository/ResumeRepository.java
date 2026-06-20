package com.anwar.interview_ai.repository;

import com.anwar.interview_ai.entity.Resume;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface ResumeRepository  extends JpaRepository<Resume, Long> {
}
