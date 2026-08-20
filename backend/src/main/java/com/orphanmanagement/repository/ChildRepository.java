package com.orphanmanagement.repository;

import com.orphanmanagement.entity.Child;
import com.orphanmanagement.entity.enums.ChildStatus;
import com.orphanmanagement.entity.enums.Gender;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Repository
public interface ChildRepository extends JpaRepository<Child, Long> {

    Optional<Child> findByChildCode(String childCode);

    boolean existsByChildCode(String childCode);

    long countByStatusAndIsDeletedFalse(ChildStatus status);

    long countByIsDeletedFalse();

    @Query("SELECT c FROM Child c WHERE " +
           "c.isDeleted = false AND " +
           "(:query IS NULL OR LOWER(c.firstName) LIKE LOWER(CONCAT('%', :query, '%')) OR " +
           "LOWER(c.lastName) LIKE LOWER(CONCAT('%', :query, '%')) OR " +
           "LOWER(c.childCode) LIKE LOWER(CONCAT('%', :query, '%'))) AND " +
           "(:gender IS NULL OR c.gender = :gender) AND " +
           "(:status IS NULL OR c.status = :status) AND " +
           "(:admissionAfter IS NULL OR c.admissionDate >= :admissionAfter)")
    Page<Child> searchChildren(
            @Param("query") String query,
            @Param("gender") Gender gender,
            @Param("status") ChildStatus status,
            @Param("admissionAfter") LocalDate admissionAfter,
            Pageable pageable);

    List<Child> findTop5ByIsDeletedFalseOrderByAdmissionDateDesc();
}
