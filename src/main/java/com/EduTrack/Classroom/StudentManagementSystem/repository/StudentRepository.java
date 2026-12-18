package com.EduTrack.Classroom.StudentManagementSystem.repository;

import com.EduTrack.Classroom.StudentManagementSystem.entity.StudentEntity;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.List;
import java.util.Optional;

public interface StudentRepository extends MongoRepository<StudentEntity, String>
{
    boolean existsByEmail(String email);

    // Returns only active students in a batch (soft delete aware)
    List<StudentEntity> findByBatchNameAndActiveTrue(String batchName);

    // Returns all students in a batch (used by BatchService soft delete)
    List<StudentEntity> findByBatchName(String batchName);

    // Case-insensitive partial name search, only active students
    List<StudentEntity> findByNameContainingIgnoreCaseAndActiveTrue(String name);

    Optional<StudentEntity> findByEmail(String email);

    void deleteByBatchName(String batchName);
}
