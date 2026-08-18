package com.hiretrack.repository;

import com.hiretrack.entity.Application;
import com.hiretrack.entity.ApplicationStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ApplicationRepository extends JpaRepository<Application, Long> {

    List<Application> findByStatus(ApplicationStatus status);

    List<Application> findByCompanyId(Long companyId);

    // Custom JPQL Query: High-paying roles filter
    @Query("SELECT a FROM Application a WHERE a.ctcOffered >= :minCtc ORDER BY a.ctcOffered DESC")
    List<Application> findHighPayingApplications(@Param("minCtc") Double minCtc);
}