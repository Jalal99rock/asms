package com.onnorokom.asms.repository;

import com.onnorokom.asms.entity.TeacherSubjectAssignment;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface TeacherSubjectAssignmentRepository extends JpaRepository<TeacherSubjectAssignment, Long> {
    List<TeacherSubjectAssignment> findByTeacher_Id(Long teacherId);
    boolean existsByTeacher_IdAndSubject_Id(Long teacherId, Long subjectId);
}
