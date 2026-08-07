package com.onnorokom.asms.repository;

import com.onnorokom.asms.entity.Subject;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface SubjectRepository extends JpaRepository<Subject, Long> {
    List<Subject> findBySchoolClass_Id(Long classId);
}
