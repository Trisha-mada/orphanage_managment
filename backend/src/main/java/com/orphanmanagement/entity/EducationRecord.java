package com.orphanmanagement.entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.orphanmanagement.entity.enums.EnrollmentStatus;
import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "education_records")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class EducationRecord extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "child_id", nullable = false)
    @JsonIgnore
    private Child child;

    @Column(name = "institution_name", length = 150, nullable = false)
    private String institutionName;

    @Column(name = "grade_level", length = 50, nullable = false)
    private String gradeLevel;

    @Column(name = "academic_year", length = 20, nullable = false)
    private String academicYear;

    @Column(name = "performance_summary", columnDefinition = "TEXT")
    private String performanceSummary;

    @Enumerated(EnumType.STRING)
    @Column(name = "enrollment_status", length = 30, nullable = false)
    @Builder.Default
    private EnrollmentStatus enrollmentStatus = EnrollmentStatus.ENROLLED;
}
