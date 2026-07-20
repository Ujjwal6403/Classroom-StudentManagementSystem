package com.EduTrack.Classroom.StudentManagementSystem.repository;

import com.EduTrack.Classroom.StudentManagementSystem.entity.StudentEntity;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.List;

public interface StudentRepository extends MongoRepository<StudentEntity,String>
{
    boolean existsByEmail(String email);

    List<StudentEntity> findByBatchname(String batchname);
}
