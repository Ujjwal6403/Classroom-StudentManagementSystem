package com.EduTrack.Classroom.StudentManagementSystem.controller;

import com.EduTrack.Classroom.StudentManagementSystem.DTO.BatchRequestDTO;
import com.EduTrack.Classroom.StudentManagementSystem.DTO.BatchResponseDTO;
import com.EduTrack.Classroom.StudentManagementSystem.Responce.ApiResponse;
import com.EduTrack.Classroom.StudentManagementSystem.service.BatchService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/batches")
@Tag(name = "Batch", description = "APIs for managing batches")
public class BatchController
{
    @Autowired
    private BatchService batchService;


    @PostMapping
    @Operation(summary = "Create a new batch")
    public ResponseEntity<ApiResponse<BatchResponseDTO>> createBatch(@Valid @RequestBody BatchRequestDTO requestDTO)
    {
        BatchResponseDTO responseDTO = batchService.createBatch(requestDTO);
        return ResponseEntity.ok(ApiResponse.success("Batch created successfully", responseDTO));
    }

    @GetMapping
    @Operation(summary = "Get all batches")
    public ResponseEntity<ApiResponse<List<BatchResponseDTO>>> getAllBatch()
    {
        List<BatchResponseDTO> batches = batchService.getAllBatches();
        return ResponseEntity.ok(ApiResponse.success("Batches fetched successfully", batches));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get a batch by ID")
    public ResponseEntity<ApiResponse<BatchResponseDTO>> getBatchById(@PathVariable String id)
    {
        BatchResponseDTO responseDTO = batchService.getBatchById(id);
        return ResponseEntity.ok(ApiResponse.success("Batch fetched successfully", responseDTO));
    }

    @PutMapping("/{id}")
    @Operation(summary = "Update a batch by ID")
    public ResponseEntity<ApiResponse<BatchResponseDTO>> updateBatch(@PathVariable String id,
                                                                      @Valid @RequestBody BatchRequestDTO requestDTO)
    {
        BatchResponseDTO responseDTO = batchService.updateBatch(id, requestDTO);
        return ResponseEntity.ok(ApiResponse.success("Batch updated successfully", responseDTO));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Delete a batch by ID")
    public ResponseEntity<ApiResponse<Void>> deleteBatch(@PathVariable String id)
    {
        batchService.deleteBatch(id);
        return ResponseEntity.ok(ApiResponse.success("Batch deleted successfully", null));
    }
}
