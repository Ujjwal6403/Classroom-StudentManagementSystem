package com.EduTrack.Classroom.StudentManagementSystem.service;

import com.EduTrack.Classroom.StudentManagementSystem.DTO.StudentRequestDTO;
import com.EduTrack.Classroom.StudentManagementSystem.DTO.StudentResponseDTO;
import com.EduTrack.Classroom.StudentManagementSystem.Exception.BatchNotFoundException;
import com.EduTrack.Classroom.StudentManagementSystem.Exception.DuplicateEmailException;
import com.EduTrack.Classroom.StudentManagementSystem.Exception.StudentNotFoundException;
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
class StudentServiceTest
{
    @Mock
    private StudentRepository studentRepository;

    @Mock
    private BatchRepository batchRepository;

    @InjectMocks
    private StudentService studentService;

    private StudentRequestDTO requestDTO;
    private StudentEntity studentEntity;
    private BatchEntity batchEntity;

    @BeforeEach
    void setUp()
    {
        requestDTO = new StudentRequestDTO("Ujwal", "ujwal@test.com", "Java-Batch-1", "9876543210", "Pune");

        studentEntity = new StudentEntity();
        studentEntity.setId("student-001");
        studentEntity.setName("Ujwal");
        studentEntity.setEmail("ujwal@test.com");
        studentEntity.setBatchName("Java-Batch-1");
        studentEntity.setPhoneNumber("9876543210");
        studentEntity.setAddress("Pune");
        studentEntity.setActive(true);

        batchEntity = new BatchEntity();
        batchEntity.setId("batch-001");
        batchEntity.setBatchName("Java-Batch-1");
        batchEntity.setCourse("Java Full Stack");
        batchEntity.setDuration("6 months");
        batchEntity.setFees(15000.0);
        batchEntity.setActive(true);
    }

    // -----------------------------------------------------------------------
    // CREATE STUDENT TESTS
    // -----------------------------------------------------------------------

    @Test
    void createStudent_Success()
    {
        when(studentRepository.existsByEmail(requestDTO.getEmail())).thenReturn(false);
        when(batchRepository.findByBatchName(requestDTO.getBatchName())).thenReturn(Optional.of(batchEntity));
        when(studentRepository.save(any(StudentEntity.class))).thenReturn(studentEntity);

        StudentResponseDTO response = studentService.createStudent(requestDTO);

        assertThat(response).isNotNull();
        assertThat(response.getName()).isEqualTo("Ujwal");
        assertThat(response.getEmail()).isEqualTo("ujwal@test.com");
        verify(studentRepository, times(1)).save(any(StudentEntity.class));
    }

    @Test
    void createStudent_ThrowsDuplicateEmailException()
    {
        when(studentRepository.existsByEmail(requestDTO.getEmail())).thenReturn(true);

        assertThatThrownBy(() -> studentService.createStudent(requestDTO))
                .isInstanceOf(DuplicateEmailException.class)
                .hasMessageContaining("Email already exists");

        verify(studentRepository, never()).save(any());
    }

    @Test
    void createStudent_ThrowsBatchNotFoundException()
    {
        when(studentRepository.existsByEmail(requestDTO.getEmail())).thenReturn(false);
        when(batchRepository.findByBatchName(requestDTO.getBatchName())).thenReturn(Optional.empty());

        assertThatThrownBy(() -> studentService.createStudent(requestDTO))
                .isInstanceOf(BatchNotFoundException.class)
                .hasMessageContaining("Batch not found");

        verify(studentRepository, never()).save(any());
    }

    // -----------------------------------------------------------------------
    // GET STUDENT BY ID TESTS
    // -----------------------------------------------------------------------

    @Test
    void getStudentById_Success()
    {
        when(studentRepository.findById("student-001")).thenReturn(Optional.of(studentEntity));

        StudentResponseDTO response = studentService.getStudentById("student-001");

        assertThat(response.getId()).isEqualTo("student-001");
        assertThat(response.getName()).isEqualTo("Ujwal");
    }

    @Test
    void getStudentById_ThrowsStudentNotFoundException_WhenNotExists()
    {
        when(studentRepository.findById("invalid-id")).thenReturn(Optional.empty());

        assertThatThrownBy(() -> studentService.getStudentById("invalid-id"))
                .isInstanceOf(StudentNotFoundException.class)
                .hasMessageContaining("Student not found");
    }

    @Test
    void getStudentById_ThrowsStudentNotFoundException_WhenSoftDeleted()
    {
        studentEntity.setActive(false);
        when(studentRepository.findById("student-001")).thenReturn(Optional.of(studentEntity));

        assertThatThrownBy(() -> studentService.getStudentById("student-001"))
                .isInstanceOf(StudentNotFoundException.class);
    }

    // -----------------------------------------------------------------------
    // GET ALL STUDENTS TESTS
    // -----------------------------------------------------------------------

    @Test
    void getAllStudents_ReturnsOnlyActiveStudents()
    {
        StudentEntity inactiveStudent = new StudentEntity();
        inactiveStudent.setId("student-002");
        inactiveStudent.setActive(false);

        Page<StudentEntity> page = new PageImpl<>(List.of(studentEntity, inactiveStudent));
        when(studentRepository.findAll(any(Pageable.class))).thenReturn(page);

        List<StudentResponseDTO> result = studentService.getAllStudents(0, 10, "name", "asc");

        // Should only return 1 active student
        assertThat(result).hasSize(1);
        assertThat(result.get(0).isActive()).isTrue();
    }

    // -----------------------------------------------------------------------
    // UPDATE STUDENT TESTS
    // -----------------------------------------------------------------------

    @Test
    void updateStudent_Success()
    {
        when(studentRepository.findById("student-001")).thenReturn(Optional.of(studentEntity));
        when(batchRepository.findByBatchName(anyString())).thenReturn(Optional.of(batchEntity));
        when(studentRepository.save(any(StudentEntity.class))).thenReturn(studentEntity);

        StudentResponseDTO response = studentService.updateStudent("student-001", requestDTO);

        assertThat(response).isNotNull();
        verify(studentRepository).save(any(StudentEntity.class));
    }

    @Test
    void updateStudent_ThrowsStudentNotFoundException()
    {
        when(studentRepository.findById("invalid-id")).thenReturn(Optional.empty());

        assertThatThrownBy(() -> studentService.updateStudent("invalid-id", requestDTO))
                .isInstanceOf(StudentNotFoundException.class);
    }

    // -----------------------------------------------------------------------
    // DELETE STUDENT TESTS (Soft Delete)
    // -----------------------------------------------------------------------

    @Test
    void deleteStudent_SoftDelete_Success()
    {
        when(studentRepository.findById("student-001")).thenReturn(Optional.of(studentEntity));
        when(studentRepository.save(any(StudentEntity.class))).thenReturn(studentEntity);

        studentService.deleteStudent("student-001");

        // Verify soft delete: save was called with active = false
        verify(studentRepository).save(argThat(s -> !s.isActive()));
        // Hard delete should NEVER be called
        verify(studentRepository, never()).deleteById(anyString());
    }

    @Test
    void deleteStudent_ThrowsStudentNotFoundException()
    {
        when(studentRepository.findById("invalid-id")).thenReturn(Optional.empty());

        assertThatThrownBy(() -> studentService.deleteStudent("invalid-id"))
                .isInstanceOf(StudentNotFoundException.class);
    }

    // -----------------------------------------------------------------------
    // SEARCH TESTS
    // -----------------------------------------------------------------------

    @Test
    void searchStudentByName_ReturnsMatchingActiveStudents()
    {
        when(studentRepository.findByNameContainingIgnoreCaseAndActiveTrue("Ujwal"))
                .thenReturn(List.of(studentEntity));

        List<StudentResponseDTO> result = studentService.searchStudentByName("Ujwal");

        assertThat(result).hasSize(1);
        assertThat(result.get(0).getName()).isEqualTo("Ujwal");
    }

    @Test
    void searchStudentByName_ReturnsEmptyList_WhenNoMatch()
    {
        when(studentRepository.findByNameContainingIgnoreCaseAndActiveTrue("XYZ"))
                .thenReturn(List.of());

        List<StudentResponseDTO> result = studentService.searchStudentByName("XYZ");

        assertThat(result).isEmpty();
    }
}
