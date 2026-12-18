package com.EduTrack.Classroom.StudentManagementSystem.service;

import com.EduTrack.Classroom.StudentManagementSystem.DTO.BatchRequestDTO;
import com.EduTrack.Classroom.StudentManagementSystem.DTO.BatchResponseDTO;
import com.EduTrack.Classroom.StudentManagementSystem.Exception.BatchNotFoundException;
import com.EduTrack.Classroom.StudentManagementSystem.Exception.DuplicateBatchException;
import com.EduTrack.Classroom.StudentManagementSystem.entity.BatchEntity;
import com.EduTrack.Classroom.StudentManagementSystem.repository.BatchRepository;
import com.EduTrack.Classroom.StudentManagementSystem.repository.StudentRepository;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class BatchService
{
    @Autowired
    private BatchRepository batchRepository;

    @Autowired
    private StudentRepository studentRepository;

    // --- Helper: map entity → response DTO ---
    private BatchResponseDTO mapToResponseDTO(BatchEntity batch)
    {
        BatchResponseDTO responseDTO = new BatchResponseDTO();
        responseDTO.setId(batch.getId());
        responseDTO.setBatchName(batch.getBatchName());
        responseDTO.setCourse(batch.getCourse());
        responseDTO.setDuration(batch.getDuration());
        responseDTO.setFees(batch.getFees());
        responseDTO.setActive(batch.isActive());
        responseDTO.setCreatedAt(batch.getCreatedAt());
        responseDTO.setUpdatedAt(batch.getUpdatedAt());
        return responseDTO;
    }

    public BatchResponseDTO createBatch(BatchRequestDTO requestDTO)
    {
        if (batchRepository.existsByBatchName(requestDTO.getBatchName()))
        {
            throw new DuplicateBatchException("Batch with name '" + requestDTO.getBatchName() + "' already exists");
        }

        BatchEntity batch = new BatchEntity();
        batch.setBatchName(requestDTO.getBatchName());
        batch.setCourse(requestDTO.getCourse());
        batch.setDuration(requestDTO.getDuration());
        batch.setFees(requestDTO.getFees());
        batch.setActive(true);

        return mapToResponseDTO(batchRepository.save(batch));
    }

    public List<BatchResponseDTO> getAllBatches(int page, int size, String sortBy, String direction)
    {
        Sort sort = direction.equalsIgnoreCase("asc")
                ? Sort.by(sortBy).ascending()
                : Sort.by(sortBy).descending();

        Pageable pageable = PageRequest.of(page, size, sort);
        Page<BatchEntity> batches = batchRepository.findAll(pageable);

        // Only return active (not soft-deleted) batches
        return batches.getContent().stream()
                .filter(BatchEntity::isActive)
                .map(this::mapToResponseDTO)
                .collect(Collectors.toList());
    }

    public BatchResponseDTO getBatchById(String id)
    {
        BatchEntity batch = batchRepository.findById(id)
                .orElseThrow(() -> new BatchNotFoundException("Batch not found with id: " + id));

        if (!batch.isActive())
        {
            throw new BatchNotFoundException("Batch not found with id: " + id);
        }
        return mapToResponseDTO(batch);
    }

    public BatchResponseDTO getBatchByName(String batchName)
    {
        BatchEntity batch = batchRepository.findByBatchName(batchName)
                .orElseThrow(() -> new BatchNotFoundException("Batch not found with name: " + batchName));

        if (!batch.isActive())
        {
            throw new BatchNotFoundException("Batch not found with name: " + batchName);
        }
        return mapToResponseDTO(batch);
    }

    public BatchResponseDTO updateBatch(String id, BatchRequestDTO requestDTO)
    {
        BatchEntity existingBatch = batchRepository.findById(id)
                .orElseThrow(() -> new BatchNotFoundException("Batch not found with id: " + id));

        if (!existingBatch.isActive())
        {
            throw new BatchNotFoundException("Batch not found with id: " + id);
        }

        if (batchRepository.existsByBatchNameAndIdNot(requestDTO.getBatchName(), id))
        {
            throw new DuplicateBatchException(
                    "Batch with name '" + requestDTO.getBatchName() + "' already exists");
        }

        existingBatch.setBatchName(requestDTO.getBatchName());
        existingBatch.setCourse(requestDTO.getCourse());
        existingBatch.setDuration(requestDTO.getDuration());
        existingBatch.setFees(requestDTO.getFees());

        return mapToResponseDTO(batchRepository.save(existingBatch));
    }

    // Soft delete — marks batch and its students as inactive
    public void deleteBatch(String id)
    {
        BatchEntity batch = batchRepository.findById(id)
                .orElseThrow(() -> new BatchNotFoundException("Batch not found with id: " + id));

        if (!batch.isActive())
        {
            throw new BatchNotFoundException("Batch not found with id: " + id);
        }

        // Soft delete all students belonging to this batch
        studentRepository.findByBatchName(batch.getBatchName())
                .forEach(student -> {
                    student.setActive(false);
                    studentRepository.save(student);
                });

        batch.setActive(false);
        batchRepository.save(batch);
    }
}
