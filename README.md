# HireTrack API — Placement & Interview Tracking Backend

A production-ready Java REST API built with **Spring Boot 4.1**, **PostgreSQL (Neon)**, **Spring Security (JWT)**, **Spring Cache**, and **Spring AI** (OpenAI-compatible / Groq). Track job applications, prevent interview scheduling conflicts, cache pipeline analytics, and run AI-powered Resume-to-JD matching.

## Architecture

```text
Client / Postman ──► Spring Security (JWT Filter) ──► REST Controllers
                                                            │
      ┌─────────────────────────────────────────────────────┼───────────────────────────────┐
      ▼                                                     ▼                               ▼
Core Services (Spring Cache)                    DSA Components                  ResumeAnalyzerService
(Analytics, Applications, Rounds)          (Interval Overlap, PrefixTrie)     (Spring AI ChatClient)
      │                                                                                     │
      ▼                                                                                     ▼
PostgreSQL (Neon / JPA)                                                    OpenAI-Compatible API (Groq)
```

## Key Features
* **AI Resume-to-JD Analyzer (`POST /api/v1/ai/analyze-resume`):** Uses **Spring AI `ChatClient`** with an OpenAI-compatible starter (configured for Groq `openai/gpt-oss-120b` by default) to return structured JSON containing `matchScore`, `strengths`, `missingSkills`, `interviewQuestions`, and a concise `summary`.
* **Provider-Agnostic AI Config:** Swap `AI_BASE_URL`, `GROQ_API_KEY`, and `AI_MODEL` via environment variables to point at Groq, OpenRouter, or OpenAI without changing Java code.
* **Spring Cache (`@Cacheable` / `@CacheEvict`):** Caches pipeline analytics in `AnalyticsService` and automatically evicts stale entries whenever applications or interview rounds change.
* **Stateless JWT Security & Validation:** Secures all business and AI endpoints behind a JWT filter with DTO input validation (`@Valid`, `@NotBlank`, `@Size`) and centralized error handling.
* **DSA-Backed Features:** Includes an interval-overlap conflict detector for interview scheduling and a `PrefixTrie` autocomplete search.
* **Automated Unit Tests:** JUnit 5 + Mockito test suite covering `AnalyticsService`, `InterviewRoundService` (conflict detection), and `ResumeAnalyzerService` (AI response validation) — **8/8 passing**.

## Tech Stack
* **Backend:** Java 21, Spring Boot 4.1.0, Spring Web MVC, Spring Data JPA, Spring Security (JJWT), Spring Cache
* **AI Integration:** Spring AI 2.0 (`spring-ai-starter-model-openai`)
* **Database:** PostgreSQL (Neon serverless / local fallback)
* **Testing & Docs:** JUnit 5, Mockito, AssertJ, OpenAPI / Swagger UI
* **DevOps:** Docker, Maven

## Environment Variables
Keep secrets out of Git by setting these in your terminal or `.env`:

```env
PORT=8081
SPRING_DATASOURCE_URL=jdbc:postgresql://<host>/<db>?sslmode=require
SPRING_DATASOURCE_USERNAME=<username>
SPRING_DATASOURCE_PASSWORD=<password>
AI_BASE_URL=[https://api.groq.com/openai/v1](https://api.groq.com/openai/v1)
GROQ_API_KEY=<your_groq_api_key>
AI_MODEL=openai/gpt-oss-120b
```

## Quickstart

```powershell
# 1. Run unit tests (no live DB or API key required)
.\mvnw.cmd test -Dtest="*ServiceTest"

# 2. Set your Groq API key and start the server
$env:GROQ_API_KEY="gsk_your_actual_key_here"
$env:PORT="8081"
.\mvnw.cmd spring-boot:run
```

## Key Endpoints
| Method | Endpoint | Auth | Description |
| :--- | :--- | :--- | :--- |
| `POST` | `/api/v1/auth/register` | Public | Register user and receive JWT |
| `POST` | `/api/v1/auth/login` | Public | Authenticate and receive JWT |
| `GET` | `/api/v1/analytics` | Bearer JWT | Cached pipeline analytics summary |
| `POST` | `/api/v1/ai/analyze-resume` | Bearer JWT | AI Resume-to-JD structured match analysis |

## Live Demo
* **Interactive API Docs (Swagger UI):** https://hiretrack-api-zpt1.onrender.com/swagger-ui/index.html *(free tier — may take ~50s to wake up)*
* **API Base URL:** `https://hiretrack-api-zpt1.onrender.com` *(JWT-protected endpoints; paste into Postman)*
