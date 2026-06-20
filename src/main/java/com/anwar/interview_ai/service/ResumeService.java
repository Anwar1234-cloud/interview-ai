package com.anwar.interview_ai.service;

import com.anwar.interview_ai.entity.InterviewQuestion;
import com.anwar.interview_ai.entity.Resume;
import com.anwar.interview_ai.repository.InterviewQuestionRepository;
import com.anwar.interview_ai.repository.ResumeRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

@Service
@RequiredArgsConstructor
public class ResumeService {

    private final ResumeRepository resumeRepository;
    private final PdfService pdfService;
    private final GeminiService geminiService;
    private final InterviewQuestionRepository questionRepository;

    public Resume uploadResume(
            MultipartFile file
    ){
        try{
            String filename =
                    file.getOriginalFilename();

            String uploadDir = "uploads/";

            Path path = Paths.get(uploadDir + filename);

            Files.createDirectories(
                    path.getParent()
            );

            Files.write(
                    path,
                    file.getBytes()
            );

            // Extract PDF Text
            String extractedText =
                    pdfService.extractText(path.toString());

            String aiResponse = geminiService.generateQuestions(
                    extractedText
            );
            System.out.println(aiResponse);

            System.out.println("===== PDF TEXT =====");
            System.out.println(extractedText);

            Resume resume = new Resume();

            resume.setFileName(filename);
            resume.setFilePath(path.toString());
            resume.setAiQuestions(aiResponse);
            resume.setResumeText(extractedText);

            resume = resumeRepository.save(resume);

            saveQuestions(aiResponse, resume);


            return resume;

        } catch (Exception e){
            throw new RuntimeException(e.getMessage()
            );

        }


    }

    private void saveQuestions(
            String aiResponse,
            Resume savedResume
    ) {

        try {

            ObjectMapper mapper = new ObjectMapper();

            String cleanedJson = aiResponse
                    .replace("```json", "")
                    .replace("```", "")
                    .trim();

            JsonNode root =
                    mapper.readTree(cleanedJson);

            saveCategory(
                    root.get("technical"),
                    "TECHNICAL",
                    savedResume
            );

            saveCategory(
                    root.get("hr"),
                    "HR",
                    savedResume
            );

            saveCategory(
                    root.get("project"),
                    "PROJECT",
                    savedResume
            );

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void saveCategory(
            JsonNode questions,
            String category,
            Resume savedResume
    ) {

        if (questions == null || !questions.isArray()) {
            return;
        }

        for (JsonNode q : questions) {

            System.out.println(
                    "Saving " + category +
                            " Question: " +
                            q.get("question").asText()
            );

            InterviewQuestion question =
                    InterviewQuestion.builder()
                            .category(category)
                            .difficulty(
                                    q.get("difficulty").asText()
                            )
                            .question(
                                    q.get("question").asText()
                            )
                            .createdAt(
                                    java.time.LocalDateTime.now()
                            )
                            .resume(savedResume)
                            .build();

            questionRepository.save(question);
        }
    }

    public Resume getResume(Long id) {
        return resumeRepository
                .findById(id)
                .orElseThrow(() ->
                        new RuntimeException("Resume not found with id: " + id));
    }

}
