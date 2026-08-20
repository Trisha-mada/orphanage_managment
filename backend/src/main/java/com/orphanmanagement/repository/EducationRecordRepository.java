package com.orphanmanagement.repository;

import com.orphanmanagement.entity.EducationRecord;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface EducationRecordRepository extends JpaRepository<EducationRecord, Long> {
    List<EducationRecord> findByChildIdOrderByAcademicYearDesc(Long childId);
}
