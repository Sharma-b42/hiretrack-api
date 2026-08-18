package com.hiretrack.repository;

import com.hiretrack.entity.InterviewQuestion;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface InterviewQuestionRepository extends JpaRepository<InterviewQuestion, Long> {

    List<InterviewQuestion> findByTopicIgnoreCase(String topic);

    List<InterviewQuestion> findByDifficultyIgnoreCase(String difficulty);

    List<InterviewQuestion> findByInterviewRoundId(Long roundId);
}