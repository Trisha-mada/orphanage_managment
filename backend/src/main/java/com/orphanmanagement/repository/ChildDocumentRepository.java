package com.orphanmanagement.repository;

import com.orphanmanagement.entity.ChildDocument;
import com.orphanmanagement.entity.enums.DocumentType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ChildDocumentRepository extends JpaRepository<ChildDocument, Long> {
    List<ChildDocument> findByChildIdOrderByUploadedAtDesc(Long childId);
    List<ChildDocument> findByChildIdAndDocumentTypeOrderByUploadedAtDesc(Long childId, DocumentType documentType);
}
