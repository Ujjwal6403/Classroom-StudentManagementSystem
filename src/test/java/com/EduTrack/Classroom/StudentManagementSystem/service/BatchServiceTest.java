package com.EduTrack.Classroom.StudentManagementSystem.service;

import com.EduTrack.Classroom.StudentManagementSystem.DTO.BatchRequestDTO;
import com.EduTrack.Classroom.StudentManagementSystem.DTO.BatchResponseDTO;
import com.EduTrack.Classroom.StudentManagementSystem.Exception.BatchNotFoundException;
import com.EduTrack.Classroom.StudentManagementSystem.Exception.DuplicateBatchException;
import com.EduTrack.Classroom.StudentManagementSystem.entity.BatchEntity;
import com.EduTrack.Classroom.StudentManagementSystem.entity.StudentEntity;
import com.EduTrack.Classroom.StudentManagementSystem.repository.BatchRepository;
import com.EduTrack.Classroom.StudentManagementSystem.repository.StudentRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.*;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class BatchServiceTest
{
    @Mock
    private BatchRepository batchRepository;

    @Mock
    private StudentRepository studentRepository;

    @InjectMocks
    private BatchService batchService;

    private BatchRequestDTO requestDTO;
    private BatchEntity batchEntity;

    @BeforeEach
    void setUp()
    {
        requestDTO = new BatchRequestDTO("Java-Batch-1", "Java Full Stack", "6 months", 15000.0);

        batchEntity = new BatchEntity();
        batchEntity.setId("batch-001");
        batchEntity.setBatchName("Java-Batch-1");
        batchEntity.setCourse("Java Full Stack");
        batchEntity.setDuration("6 months");
        batchEntity.setFees(15000.0);
        batchEntity.setActive(true);
    }

    // -----------------------------------------------------------------------
    // CREATE BATCH TESTS
    // -----------------------------------------------------------------------

    @Test
    void createBatch_Success()
    {
        when(batchRepository.existsByBatchName(requestDTO.getBatchName())).thenReturn(false);
        when(batchRepository.save(any(BatchEntity.class))).thenReturn(batchEntity);

        BatchResponseDTO response = batchService.createBatch(requestDTO);

        assertThat(response).isNotNull();
        assertThat(response.getBatchName()).isEqualTo("Java-Batch-1");
        assertThat(response.getCourse()).isEqualTo("Java Full Stack");
        assertThat(response.getFees()).isEqualTo(15000.0);
        verify(batchRepository, times(1)).save(any(BatchEntity.class));
    }

    @Test
    void createBatch_ThrowsDuplicateBatchException()
    {
        when(batchRepository.existsByBatchName(requestDTO.getBatchName())).thenReturn(true);

        assertThatThrownBy(() -> batchService.createBatch(requestDTO))
                .isInstanceOf(DuplicateBatchException.class)
                .hasMessageContaining("already exists");

        verify(batchRepository, never()).save(any());
    }

    // -----------------------------------------------------------------------
    // GET BATCH BY ID TESTS
    // -----------------------------------------------------------------------

    @Test
    void getBatchById_Success()
    {
        when(batchRepository.findById("batch-001")).thenReturn(Optional.of(batchEntity));

        BatchResponseDTO response = batchService.getBatchById("batch-001");

        assertThat(response.getId()).isEqualTo("batch-001");
        assertThat(response.getBatchName()).isEqualTo("Java-Batch-1");
    }

    @Test
    void getBatchById_ThrowsBatchNotFoundException_WhenNotExists()
    {
        when(batchRepository.findById("invalid-id")).thenReturn(Optional.empty());

        assertThatThrownBy(() -> batchService.getBatchById("invalid-id"))
                .isInstanceOf(BatchNotFoundException.class)
                .hasMessageContaining("Batch not found");
    }

    @Test
    void getBatchById_ThrowsBatchNotFoundException_WhenSoftDeleted()
    {
        batchEntity.setActive(false);
        when(batchRepository.findById("batch-001")).thenReturn(Optional.of(batchEntity));

        assertThatThrownBy(() -> batchService.getBatchById("batch-001"))
                .isInstanceOf(BatchNotFoundException.class);
    }

    // -----------------------------------------------------------------------
    // GET BATCH BY NAME TESTS
    // -----------------------------------------------------------------------

    @Test
    void getBatchByName_Success()
    {
        when(batchRepository.findByBatchName("Java-Batch-1")).thenReturn(Optional.of(batchEntity));

        BatchResponseDTO response = batchService.getBatchByName("Java-Batch-1");

        assertThat(response.getBatchName()).isEqualTo("Java-Batch-1");
    }

    @Test
    void getBatchByName_ThrowsBatchNotFoundException()
    {
        when(batchRepository.findByBatchName("Unknown")).thenReturn(Optional.empty());

        assertThatThrownBy(() -> batchService.getBatchByName("Unknown"))
                .isInstanceOf(BatchNotFoundException.class);
    }

    // -----------------------------------------------------------------------
    // GET ALL BATCHES TESTS
    // -----------------------------------------------------------------------

    @Test
    void getAllBatches_ReturnsOnlyActiveBatches()
    {
        BatchEntity inactiveBatch = new BatchEntity();
        inactiveBatch.setId("batch-002");
        inactiveBatch.setActive(false);

        Page<BatchEntity> page = new PageImpl<>(List.of(batchEntity, inactiveBatch));
        when(batchRepository.findAll(any(Pageable.class))).thenReturn(page);

        List<BatchResponseDTO> result = batchService.getAllBatches(0, 10, "batchName", "asc");

        // Should only return 1 active batch
        assertThat(result).hasSize(1);
        assertThat(result.get(0).isActive()).isTrue();
    }

    // -----------------------------------------------------------------------
    // UPDATE BATCH TESTS
    // -----------------------------------------------------------------------

    @Test
    void updateBatch_Success()
    {
        when(batchRepository.findById("batch-001")).thenReturn(Optional.of(batchEntity));
        when(batchRepository.existsByBatchNameAndIdNot(anyString(), anyString())).thenReturn(false);
        when(batchRepository.save(any(BatchEntity.class))).thenReturn(batchEntity);

        BatchResponseDTO response = batchService.updateBatch("batch-001", requestDTO);

        assertThat(response).isNotNull();
        verify(batchRepository).save(any(BatchEntity.class));
    }

    @Test
    void updateBatch_ThrowsDuplicateBatchException()
    {
        when(batchRepository.findById("batch-001")).thenReturn(Optional.of(batchEntity));
        when(batchRepository.existsByBatchNameAndIdNot(anyString(), anyString())).thenReturn(true);

        assertThatThrownBy(() -> batchService.updateBatch("batch-001", requestDTO))
                .isInstanceOf(DuplicateBatchException.class);
    }

    // -----------------------------------------------------------------------
    // DELETE BATCH TESTS (Soft Delete + Cascade)
    // -----------------------------------------------------------------------

    @Test
    void deleteBatch_SoftDelete_Success_WithCascadeToStudents()
    {
        StudentEntity student = new StudentEntity();
        student.setId("student-001");
        student.setBatchName("Java-Batch-1");
        student.setActive(true);

        when(batchRepository.findById("batch-001")).thenReturn(Optional.of(batchEntity));
        when(studentRepository.findByBatchName("Java-Batch-1")).thenReturn(List.of(student));
        when(studentRepository.save(any(StudentEntity.class))).thenReturn(student);
        when(batchRepository.save(any(BatchEntity.class))).thenReturn(batchEntity);

        batchService.deleteBatch("batch-001");

        // Student should be soft-deleted
        verify(studentRepository).save(argThat(s -> !s.isActive()));
        // Batch should be soft-deleted
        verify(batchRepository).save(argThat(b -> !b.isActive()));
        // Hard delete should NEVER be called
        verify(batchRepository, never()).deleteById(anyString());
    }

    @Test
    void deleteBatch_ThrowsBatchNotFoundException()
    {
        when(batchRepository.findById("invalid-id")).thenReturn(Optional.empty());

        assertThatThrownBy(() -> batchService.deleteBatch("invalid-id"))
                .isInstanceOf(BatchNotFoundException.class);
    }
}
