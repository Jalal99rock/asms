package com.onnorokom.asms.repository;

import com.onnorokom.asms.dto.submission.SubmissionResponse;
import com.onnorokom.asms.entity.Submission;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface SubmissionRepository extends JpaRepository<Submission, Long> {
    List<Submission> findByAssignment_Id(Long assignmentId);
    List<Submission> findByStudent_Id(Long studentId);
    Optional<Submission> findByAssignment_IdAndStudent_Id(Long assignmentId, Long studentId);
    boolean existsByAssignment_IdAndStudent_Id(Long assignmentId, Long studentId);
    List<Submission> findByAssignmentId(Long assignmentId);
}
