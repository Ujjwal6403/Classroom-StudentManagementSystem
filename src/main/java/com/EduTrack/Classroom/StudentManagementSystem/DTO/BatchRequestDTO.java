package com.EduTrack.Classroom.StudentManagementSystem.DTO;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class BatchRequestDTO
{
    @NotBlank(message = "Batch name is required")
    private String batchName;

    @NotBlank(message = "Course is required")
    private String course;

    @NotBlank(message = "Duration is required")
    private String duration;

    @NotNull(message = "Fees are required")
    @Positive(message = "Fees must be a positive number")
    private Double fees;
}
