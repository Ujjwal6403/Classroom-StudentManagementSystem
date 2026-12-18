package com.EduTrack.Classroom.StudentManagementSystem.DTO;

import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class BatchResponseDTO
{
    private String id;
    private String batchName;
    private String course;
    private String duration;
    private Double fees;
    private boolean active;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
