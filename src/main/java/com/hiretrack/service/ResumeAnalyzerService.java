package com.hiretrack.service;

import com.hiretrack.dto.ResumeAnalysisDto;
import com.hiretrack.dto.ResumeAnalysisDto.Response;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.stereotype.Service;

@Service
public class ResumeAnalyzerService {

    private final ChatClient chatClient;

    public ResumeAnalyzerService(ChatClient.Builder chatClientBuilder) {
        this.chatClient = chatClientBuilder.build();
    }

    public ResumeAnalysisDto.Response analyze(ResumeAnalysisDto.Request request) {
        ResumeAnalysisDto.Response response = chatClient.prompt()
                .system("""
                        You are a technical recruiter and hiring engineer.
                        Compare the candidate's resume against the job description and return:
                        - matchScore: integer from 0 to 100
                        - strengths: 3-5 specific matching skills or experiences
                        - missingSkills: 3-5 important skills from the JD missing in the resume
                        - interviewQuestions: 3-5 tailored technical/behavioral interview questions
                        - summary: concise 2-sentence hiring assessment
                        """)
                .user("""
                        RESUME:
                        %s

                        JOB DESCRIPTION:
                        %s
                        """.formatted(request.getResumeText(), request.getJobDescription()))
                .call()
                .entity(ResumeAnalysisDto.Response.class);

        validateResponse(response);
        return response;
    }

    public void validateResponse(ResumeAnalysisDto.Response response) {
        if (response == null) {
            throw new IllegalStateException("AI provider returned an empty response.");
        }
        if (response.getMatchScore() < 0 || response.getMatchScore() > 100) {
            throw new IllegalStateException("Invalid matchScore returned by AI: " + response.getMatchScore());
        }
    }
}