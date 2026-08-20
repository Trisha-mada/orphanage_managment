package com.orphanmanagement.repository;

import com.orphanmanagement.entity.Guardian;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface GuardianRepository extends JpaRepository<Guardian, Long> {
    List<Guardian> findByChildId(Long childId);
    Optional<Guardian> findByChildIdAndIsPrimaryTrue(Long childId);
}
