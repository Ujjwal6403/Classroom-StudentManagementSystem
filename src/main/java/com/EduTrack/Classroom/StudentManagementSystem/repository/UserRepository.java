package com.EduTrack.Classroom.StudentManagementSystem.repository;

import com.EduTrack.Classroom.StudentManagementSystem.entity.UserEntity;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.Optional;

public interface UserRepository extends MongoRepository<UserEntity, String>
{
    // Spring Data generates the query automatically from the method name
    // SELECT * FROM users WHERE username = ?
    Optional<UserEntity> findByUsername(String username);

    // Used during registration to check if username is taken
    boolean existsByUsername(String username);
}
