package com.hiretrack.repository;

import com.hiretrack.entity.InterviewRound;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface InterviewRoundRepository extends JpaRepository<InterviewRound, Long> {

    List<InterviewRound> findByApplicationId(Long applicationId);

    // Query for Interval Scheduling & Conflict Detection DSA module
    @Query("SELECT r FROM InterviewRound r WHERE r.scheduledAt BETWEEN :startTime AND :endTime ORDER BY r.scheduledAt ASC")
    List<InterviewRound> findRoundsInTimeRange(
            @Param("startTime") LocalDateTime startTime,
            @Param("endTime") LocalDateTime endTime
    );
}
