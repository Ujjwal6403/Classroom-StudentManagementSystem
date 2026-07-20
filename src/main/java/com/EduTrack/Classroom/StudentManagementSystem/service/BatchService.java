package com.EduTrack.Classroom.StudentManagementSystem.service;

import com.EduTrack.Classroom.StudentManagementSystem.DTO.BatchRequestDTO;
import com.EduTrack.Classroom.StudentManagementSystem.DTO.BatchResponseDTO;
import com.EduTrack.Classroom.StudentManagementSystem.Exception.BatchNotFoundException;
import com.EduTrack.Classroom.StudentManagementSystem.Exception.DuplicateBatchException;
import com.EduTrack.Classroom.StudentManagementSystem.entity.BatchEntity;
import com.EduTrack.Classroom.StudentManagementSystem.repository.BatchRepository;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;


import java.util.ArrayList;
import java.util.List;

@Service
public class BatchService
{
    @Autowired
    private BatchRepository batchRepository;

    public BatchResponseDTO createBatch(BatchRequestDTO requestDTO)
    {
        if(batchRepository.existsByBatchName(requestDTO.getBatchName()))
        {
            throw new DuplicateBatchException("Batch with name '" + requestDTO.getBatchName() + "' already exists");
        }
        BatchEntity batch = new BatchEntity();

        batch.setBatchName(requestDTO.getBatchName());
        batch.setCourse(requestDTO.getCourse());

        BatchEntity savedBatch = batchRepository.save(batch);

        BatchResponseDTO responseDTO = new BatchResponseDTO();

        responseDTO.setId(savedBatch.getId());
        responseDTO.setBatchName(savedBatch.getBatchName());
        responseDTO.setCourse(savedBatch.getCourse());

        return responseDTO;
    }

    public List<BatchResponseDTO> getAllBatches()
    {
       List<BatchEntity> batches = batchRepository.findAll();

       List<BatchResponseDTO> responseList  = new ArrayList<>();

       for (BatchEntity batch : batches)
       {
           BatchResponseDTO responseDTO = new BatchResponseDTO();

           responseDTO.setId(batch.getId());
           responseDTO.setBatchName(batch.getBatchName());
           responseDTO.setCourse(batch.getCourse());

           responseList.add(responseDTO);

       }

       return responseList;

    }

    public BatchResponseDTO getBatchById(String id)
    {
        BatchEntity batch = batchRepository.findById(id).orElseThrow(() ->new BatchNotFoundException("Batch Not found with id : " + id));

        BatchResponseDTO responseDTO = new BatchResponseDTO();

        responseDTO.setId(batch.getId());
        responseDTO.setBatchName(batch.getBatchName());
        responseDTO.setCourse(batch.getCourse());

        return  responseDTO;

    }

    public BatchResponseDTO  updateBatch(String id, BatchRequestDTO requestDTO)
    {
        BatchEntity existingBatch = batchRepository.findById(id).orElseThrow(() -> new BatchNotFoundException("Batch not found with id : " + id));

        existingBatch.setBatchName(requestDTO.getBatchName());
        existingBatch.setCourse(requestDTO.getCourse());

        BatchEntity updateBatch = batchRepository.save(existingBatch);

        BatchResponseDTO responseDTO = new BatchResponseDTO();

        responseDTO.setId(updateBatch.getId());
        responseDTO.setBatchName(updateBatch.getBatchName());
        responseDTO.setCourse(updateBatch.getCourse());

        return responseDTO;
    }

    public void deleteBatch(String id)
    {
        BatchEntity batch = batchRepository.findById(id).orElseThrow(()-> new BatchNotFoundException("Batch not found with id : "));

        batchRepository.delete(batch);
    }
}
