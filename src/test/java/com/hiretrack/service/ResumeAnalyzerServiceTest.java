package com.hiretrack.service;

import com.hiretrack.dto.ResumeAnalysisDto;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.ai.chat.client.ChatClient;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThatCode;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class ResumeAnalyzerServiceTest {

    private ResumeAnalyzerService service;

    @BeforeEach
    void setUp() {
        ChatClient.Builder builder = Mockito.mock(ChatClient.Builder.class);
        ChatClient chatClient = Mockito.mock(ChatClient.class);
        Mockito.when(builder.build()).thenReturn(chatClient);
        service = new ResumeAnalyzerService(builder);
    }

    @Test
    void shouldAcceptValidMatchScore() {
        ResumeAnalysisDto.Response valid = ResumeAnalysisDto.Response.builder()
                .matchScore(82)
                .strengths(List.of("Java", "Spring Boot"))
                .missingSkills(List.of("Kubernetes"))
                .interviewQuestions(List.of("Explain JWT flow"))
                .summary("Strong backend fit.")
                .build();

        assertThatCode(() -> service.validateResponse(valid))
                .doesNotThrowAnyException();
    }

    @Test
    void shouldRejectNullResponse() {
        assertThatThrownBy(() -> service.validateResponse(null))
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("empty response");
    }

    @Test
    void shouldRejectOutOfRangeMatchScore() {
        ResumeAnalysisDto.Response invalid = ResumeAnalysisDto.Response.builder()
                .matchScore(120)
                .build();

        assertThatThrownBy(() -> service.validateResponse(invalid))
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("Invalid matchScore");
    }
}