package com.orphanmanagement.repository;

import com.orphanmanagement.entity.CaseNote;
import com.orphanmanagement.entity.enums.CaseNoteCategory;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface CaseNoteRepository extends JpaRepository<CaseNote, Long> {
    List<CaseNote> findByChildIdOrderByCreatedAtDesc(Long childId);
    List<CaseNote> findByChildIdAndCategoryOrderByCreatedAtDesc(Long childId, CaseNoteCategory category);
}
