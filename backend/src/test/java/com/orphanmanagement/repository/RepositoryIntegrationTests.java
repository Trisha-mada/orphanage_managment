package com.orphanmanagement.repository;

import com.orphanmanagement.entity.*;
import com.orphanmanagement.entity.enums.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
@ActiveProfiles("test")
@Transactional
class RepositoryIntegrationTests {

    @Autowired
    private RoleRepository roleRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private ChildRepository childRepository;

    @Autowired
    private GuardianRepository guardianRepository;

    @Autowired
    private HealthRecordRepository healthRecordRepository;

    @Autowired
    private EducationRecordRepository educationRecordRepository;

    @Autowired
    private AuditLogRepository auditLogRepository;

    private Role adminRole;
    private Role staffRole;

    @BeforeEach
    void setUp() {
        adminRole = roleRepository.findByName(RoleName.ROLE_ADMIN)
                .orElseGet(() -> roleRepository.save(Role.builder()
                        .name(RoleName.ROLE_ADMIN)
                        .description("Administrator")
                        .build()));

        staffRole = roleRepository.findByName(RoleName.ROLE_STAFF)
                .orElseGet(() -> roleRepository.save(Role.builder()
                        .name(RoleName.ROLE_STAFF)
                        .description("Staff")
                        .build()));
    }

    @Test
    @DisplayName("Should create and retrieve a user with role")
    void testCreateAndFindUser() {
        User user = User.builder()
                .username("teststaff")
                .email("teststaff@example.com")
                .passwordHash("$2a$12$dummyHashedPassword")
                .fullName("Test Staff Member")
                .phone("1234567890")
                .role(staffRole)
                .isActive(true)
                .build();

        User savedUser = userRepository.save(user);
        assertThat(savedUser.getId()).isNotNull();

        Optional<User> found = userRepository.findByUsername("teststaff");
        assertThat(found).isPresent();
        assertThat(found.get().getEmail()).isEqualTo("teststaff@example.com");
        assertThat(found.get().getRole().getName()).isEqualTo(RoleName.ROLE_STAFF);
    }

    @Test
    @DisplayName("Should create child with guardians and health records")
    void testCreateChildWithAssociations() {
        Child child = Child.builder()
                .childCode("OMS-2026-0001")
                .firstName("Samuel")
                .middleName("John")
                .lastName("Doe")
                .dateOfBirth(LocalDate.of(2015, 6, 15))
                .gender(Gender.MALE)
                .admissionDate(LocalDate.of(2023, 1, 10))
                .status(ChildStatus.ACTIVE)
                .bloodGroup("O+")
                .emergencyContactName("Jane Doe")
                .emergencyContactPhone("9876543210")
                .build();

        Child savedChild = childRepository.save(child);
        assertThat(savedChild.getId()).isNotNull();
        assertThat(savedChild.getAge()).isGreaterThanOrEqualTo(10);
        assertThat(savedChild.getFullName()).isEqualTo("Samuel John Doe");

        // Add Guardian
        Guardian guardian = Guardian.builder()
                .child(savedChild)
                .fullName("Jane Doe")
                .relationship("Aunt")
                .phone("9876543210")
                .isPrimary(true)
                .build();
        guardianRepository.save(guardian);

        // Add Health Record
        HealthRecord healthRecord = HealthRecord.builder()
                .child(savedChild)
                .checkupDate(LocalDate.now())
                .heightCm(new BigDecimal("135.50"))
                .weightKg(new BigDecimal("32.00"))
                .doctorNotes("Normal growth parameters")
                .build();
        healthRecordRepository.save(healthRecord);

        // Verify query
        assertThat(guardianRepository.findByChildId(savedChild.getId())).hasSize(1);
        assertThat(healthRecordRepository.findByChildIdOrderByCheckupDateDesc(savedChild.getId())).hasSize(1);
    }

    @Test
    @DisplayName("Should filter active children and exclude soft-deleted records")
    void testSoftDeletionBehavior() {
        Child activeChild = childRepository.save(Child.builder()
                .childCode("OMS-2026-0002")
                .firstName("Alice")
                .lastName("Smith")
                .dateOfBirth(LocalDate.of(2018, 3, 20))
                .gender(Gender.FEMALE)
                .admissionDate(LocalDate.of(2024, 2, 1))
                .status(ChildStatus.ACTIVE)
                .isDeleted(false)
                .build());

        Child deletedChild = childRepository.save(Child.builder()
                .childCode("OMS-2026-0003")
                .firstName("Bob")
                .lastName("Brown")
                .dateOfBirth(LocalDate.of(2017, 8, 10))
                .gender(Gender.MALE)
                .admissionDate(LocalDate.of(2023, 5, 12))
                .status(ChildStatus.ARCHIVED)
                .isDeleted(true)
                .build());

        Page<Child> searchResults = childRepository.searchChildren(
                "Alice", null, null, null, PageRequest.of(0, 10));
        assertThat(searchResults.getContent()).hasSize(1);
        assertThat(searchResults.getContent().get(0).getChildCode()).isEqualTo("OMS-2026-0002");

        // The soft-deleted child should be automatically excluded by SQLRestriction
        Optional<Child> queriedDeleted = childRepository.findByChildCode("OMS-2026-0003");
        assertThat(queriedDeleted).isEmpty();
    }

    @Test
    @DisplayName("Should create and search audit log entries")
    void testAuditLogPersistence() {
        AuditLog log = AuditLog.builder()
                .username("admin")
                .action(AuditAction.CHILD_CREATED)
                .resourceType("CHILD")
                .resourceId("OMS-2026-0001")
                .ipAddress("127.0.0.1")
                .details("Created initial child record for Samuel Doe")
                .timestamp(LocalDateTime.now())
                .build();

        AuditLog savedLog = auditLogRepository.save(log);
        assertThat(savedLog.getId()).isNotNull();

        Page<AuditLog> logs = auditLogRepository.searchAuditLogs(
                "admin", AuditAction.CHILD_CREATED, null, null, PageRequest.of(0, 10));
        assertThat(logs.getContent()).isNotEmpty();
        assertThat(logs.getContent().get(0).getResourceId()).isEqualTo("OMS-2026-0001");
    }
}
