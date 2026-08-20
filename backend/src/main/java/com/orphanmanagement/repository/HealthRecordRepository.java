package com.orphanmanagement.repository;

import com.orphanmanagement.entity.HealthRecord;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface HealthRecordRepository extends JpaRepository<HealthRecord, Long> {
    List<HealthRecord> findByChildIdOrderByCheckupDateDesc(Long childId);
}
