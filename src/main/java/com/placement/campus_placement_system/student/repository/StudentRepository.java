package com.placement.campus_placement_system.student.repository;

import com.placement.campus_placement_system.student.entity.Student;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

/**
 * Spring Data JPA repository for {@link Student} persistence operations.
 */
public interface StudentRepository extends JpaRepository<Student, Long> {

    @Query("SELECT s FROM Student s JOIN FETCH s.user WHERE s.user.userId = :userId")
    Optional<Student> findWithUserByUserId(@Param("userId") Long userId);

    @Query(value = """
            SELECT s FROM Student s JOIN FETCH s.user u
            WHERE (:branch IS NULL OR LOWER(s.branch) = LOWER(CAST(:branch AS string)))
              AND (:search IS NULL OR LOWER(u.name) LIKE LOWER(CONCAT('%', CAST(:search AS string), '%'))
                   OR LOWER(u.email) LIKE LOWER(CONCAT('%', CAST(:search AS string), '%'))
                   OR LOWER(s.rollNumber) LIKE LOWER(CONCAT('%', CAST(:search AS string), '%')))
            """,
            countQuery = """
            SELECT COUNT(s) FROM Student s JOIN s.user u
            WHERE (:branch IS NULL OR LOWER(s.branch) = LOWER(CAST(:branch AS string)))
              AND (:search IS NULL OR LOWER(u.name) LIKE LOWER(CONCAT('%', CAST(:search AS string), '%'))
                   OR LOWER(u.email) LIKE LOWER(CONCAT('%', CAST(:search AS string), '%'))
                   OR LOWER(s.rollNumber) LIKE LOWER(CONCAT('%', CAST(:search AS string), '%')))
            """)
    Page<Student> searchStudents(
            @Param("branch") String branch,
            @Param("search") String search,
            Pageable pageable
    );

    Optional<Student> findByUser_UserId(Long userId);

    Optional<Student> findByRollNumberIgnoreCase(String rollNumber);

    boolean existsByUser_UserId(Long userId);

    boolean existsByRollNumberIgnoreCase(String rollNumber);

    boolean existsByRollNumberIgnoreCaseAndStudentIdNot(String rollNumber, Long studentId);
}
