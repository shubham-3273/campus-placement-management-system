package com.placement.campus_placement_system.student.repository;

import com.placement.campus_placement_system.student.entity.Student;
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

    Optional<Student> findByUser_UserId(Long userId);

    Optional<Student> findByRollNumberIgnoreCase(String rollNumber);

    boolean existsByUser_UserId(Long userId);

    boolean existsByRollNumberIgnoreCase(String rollNumber);

    boolean existsByRollNumberIgnoreCaseAndStudentIdNot(String rollNumber, Long studentId);
}
