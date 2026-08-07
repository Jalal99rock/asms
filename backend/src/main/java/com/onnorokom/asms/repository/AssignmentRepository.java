package com.onnorokom.asms.repository;

import com.onnorokom.asms.entity.Assignment;
import com.onnorokom.asms.entity.AssignmentStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface AssignmentRepository extends JpaRepository<Assignment, Long> {
    List<Assignment> findByTeacher_Id(Long teacherId);
    List<Assignment> findBySchoolClass_IdAndStatus(Long classId, AssignmentStatus status);
    List<Assignment> findByStatus(AssignmentStatus status);
}
