package com.EduTrack.Classroom.StudentManagementSystem.repository;

import com.EduTrack.Classroom.StudentManagementSystem.entity.BatchEntity;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.Optional;

public interface BatchRepository extends MongoRepository<BatchEntity,String>
{
    Optional<BatchEntity> findByBatchName(String batchName);

    boolean existsByBatchName(String batchName);

    boolean existsByBatchNameAndIdNot(String batchName,String id);


}
