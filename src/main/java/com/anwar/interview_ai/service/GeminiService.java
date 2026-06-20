package com.anwar.interview_ai.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ArrayNode;
import com.fasterxml.jackson.databind.node.ObjectNode;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

@Service
@RequiredArgsConstructor
public class GeminiService {

    @Value("${gemini.api.key}")
    private String apiKey;

    private final RestTemplate restTemplate;

    public String generateQuestions(String resumeText) {

        try {

            String prompt = """
                    Analyze the following resume and generate interview questions.

                    Return ONLY valid JSON.

                    {
                      "technical":[
                        {
                          "question":"",
                          "difficulty":""
                        }
                      ],
                      "hr":[
                        {
                          "question":"",
                          "difficulty":""
                        }
                      ],
                      "project":[
                        {
                          "question":"",
                          "difficulty":""
                        }
                      ]
                    }

                    Requirements:
                    - Generate 10 technical questions
                    - Generate 5 HR questions
                    - Generate 5 project questions
                    - Difficulty should be EASY, MEDIUM, or HARD

                    Resume:
                    %s
                    """.formatted(resumeText);

            String url =
                    "https://generativelanguage.googleapis.com/v1beta/models/gemini-2.5-flash:generateContent?key="
                            + apiKey;

            ObjectMapper mapper = new ObjectMapper();


            ObjectNode root = mapper.createObjectNode();

            ArrayNode contents = root.putArray("contents");

            ObjectNode contentObject = contents.addObject();

            ArrayNode parts = contentObject.putArray("parts");

            parts.addObject().put("text", prompt);

            String requestBody =
                    mapper.writeValueAsString(root);

            System.out.println("===== GEMINI REQUEST =====");
            System.out.println(requestBody);

            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);

            HttpEntity<String> entity =
                    new HttpEntity<>(requestBody, headers);

            ResponseEntity<String> response =
                    restTemplate.exchange(
                            url,
                            HttpMethod.POST,
                            entity,
                            String.class
                    );

            System.out.println("===== GEMINI RESPONSE =====");
            System.out.println(response.getBody());

            JsonNode responseJson =
                    mapper.readTree(response.getBody());

            return responseJson
                    .path("candidates")
                    .get(0)
                    .path("content")
                    .path("parts")
                    .get(0)
                    .path("text")
                    .asText();

        } catch (Exception e) {

            e.printStackTrace();

            throw new RuntimeException(
                    "Gemini API Error: " + e.getMessage(),
                    e
            );
        }
    }

    public String evaluateAnswer(String question, String answer) {

        try {

            String prompt = """
                You are an expert technical interviewer.
                Evaluate the following interview answer.

                Return ONLY valid JSON in this format:
                {
                  "score": 7,
                  "feedback": "Your explanation was clear...",
                  "strengths": "Good understanding of concepts...",
                  "improvements": "Could have mentioned..."
                }

                Requirements:
                - score must be an integer between 0 and 10
                - feedback should be 2-3 sentences
                - strengths should highlight what was good
                - improvements should suggest what to add

                Question: %s
                Answer: %s
                """.formatted(question, answer);

            String url =
                    "https://generativelanguage.googleapis.com/v1beta/models/gemini-2.5-flash:generateContent?key="
                            + apiKey;

            ObjectMapper mapper = new ObjectMapper();

            ObjectNode root = mapper.createObjectNode();
            ArrayNode contents = root.putArray("contents");
            ObjectNode contentObject = contents.addObject();
            ArrayNode parts = contentObject.putArray("parts");
            parts.addObject().put("text", prompt);

            String requestBody = mapper.writeValueAsString(root);

            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);

            HttpEntity<String> entity =
                    new HttpEntity<>(requestBody, headers);

            ResponseEntity<String> response =
                    restTemplate.exchange(
                            url,
                            HttpMethod.POST,
                            entity,
                            String.class
                    );

            JsonNode responseJson =
                    mapper.readTree(response.getBody());

            return responseJson
                    .path("candidates")
                    .get(0)
                    .path("content")
                    .path("parts")
                    .get(0)
                    .path("text")
                    .asText();

        } catch (Exception e) {
            e.printStackTrace();
            throw new RuntimeException(
                    "Gemini Evaluation Error: " + e.getMessage(), e
            );
        }
    }
}