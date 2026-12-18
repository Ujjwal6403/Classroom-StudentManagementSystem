package com.EduTrack.Classroom.StudentManagementSystem.entity;

import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.Id;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Document(collection = "batches")
public class BatchEntity
{
    @Id
    private String id;

    private String batchName;

    private String course;

    private String duration;

    private Double fees;

    // Soft delete — record stays in DB, just marked inactive
    private boolean active = true;

    // Audit fields — auto-populated by @EnableMongoAuditing
    @CreatedDate
    private LocalDateTime createdAt;

    @LastModifiedDate
    private LocalDateTime updatedAt;
}
