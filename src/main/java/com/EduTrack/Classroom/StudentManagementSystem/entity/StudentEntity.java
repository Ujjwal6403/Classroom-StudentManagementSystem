package com.EduTrack.Classroom.StudentManagementSystem.entity;

import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.Id;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Document(collection = "students")
public class StudentEntity
{
    @Id
    private String id;

    private String name;

    @Indexed(unique = true)   // MongoDB level unique constraint on email
    private String email;

    private String batchName;

    private String phoneNumber;

    private String address;

    // Soft delete — record stays in DB, just marked inactive
    private boolean active = true;

    // Audit fields — auto-populated by @EnableMongoAuditing
    @CreatedDate
    private LocalDateTime createdAt;

    @LastModifiedDate
    private LocalDateTime updatedAt;
}
