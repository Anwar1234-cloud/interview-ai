package com.anwar.interview_ai.controller;

import com.anwar.interview_ai.entity.Resume;
import com.anwar.interview_ai.service.ResumeService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.Map;

@RestController
@RequestMapping("/api/resume")
@RequiredArgsConstructor
public class ResumeController {

    private final ResumeService resumeService;

    @PostMapping("/upload")
    public ResponseEntity<Resume> uploadResume(
            @RequestParam("file") MultipartFile file) {

        Resume saved = resumeService.
                uploadResume(file);

        return ResponseEntity.ok(saved);
    }
    @GetMapping("/{id}")
    public ResponseEntity<Resume> getResume(
            @PathVariable Long id) {

        return ResponseEntity.ok(
                resumeService.getResume(id)
        );
    }
}
