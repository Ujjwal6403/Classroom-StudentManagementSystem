package com.EduTrack.Classroom.StudentManagementSystem.service;

import com.EduTrack.Classroom.StudentManagementSystem.DTO.StudentRequestDTO;
import com.EduTrack.Classroom.StudentManagementSystem.DTO.StudentResponseDTO;
import com.EduTrack.Classroom.StudentManagementSystem.Exception.BatchNotFoundException;
import com.EduTrack.Classroom.StudentManagementSystem.Exception.DuplicateEmailException;
import com.EduTrack.Classroom.StudentManagementSystem.Exception.StudentNotFoundException;
import com.EduTrack.Classroom.StudentManagementSystem.entity.StudentEntity;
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
public class StudentService
{
    @Autowired
    private StudentRepository studentRepository;

    @Autowired
    private BatchRepository batchRepository;

    // --- Helper: map entity → response DTO ---
    private StudentResponseDTO mapToResponseDTO(StudentEntity student)
    {
        StudentResponseDTO responseDTO = new StudentResponseDTO();
        responseDTO.setId(student.getId());
        responseDTO.setName(student.getName());
        responseDTO.setEmail(student.getEmail());
        responseDTO.setBatchName(student.getBatchName());
        responseDTO.setPhoneNumber(student.getPhoneNumber());
        responseDTO.setAddress(student.getAddress());
        responseDTO.setActive(student.isActive());
        responseDTO.setCreatedAt(student.getCreatedAt());
        responseDTO.setUpdatedAt(student.getUpdatedAt());
        return responseDTO;
    }

    public StudentResponseDTO createStudent(StudentRequestDTO requestDTO)
    {
        // Check duplicate email (also enforced at DB level via @Indexed)
        if (studentRepository.existsByEmail(requestDTO.getEmail()))
        {
            throw new DuplicateEmailException("Email already exists: " + requestDTO.getEmail());
        }

        // Validate that the referenced batch exists
        batchRepository.findByBatchName(requestDTO.getBatchName())
                .orElseThrow(() -> new BatchNotFoundException("Batch not found: " + requestDTO.getBatchName()));

        StudentEntity student = new StudentEntity();
        student.setName(requestDTO.getName());
        student.setEmail(requestDTO.getEmail());
        student.setBatchName(requestDTO.getBatchName());
        student.setPhoneNumber(requestDTO.getPhoneNumber());
        student.setAddress(requestDTO.getAddress());
        student.setActive(true);

        return mapToResponseDTO(studentRepository.save(student));
    }

    public List<StudentResponseDTO> getAllStudents(int page, int size, String sortBy, String direction)
    {
        Sort sort = direction.equalsIgnoreCase("asc")
                ? Sort.by(sortBy).ascending()
                : Sort.by(sortBy).descending();

        Pageable pageable = PageRequest.of(page, size, sort);
        Page<StudentEntity> students = studentRepository.findAll(pageable);

        // Only return active (not soft-deleted) students
        return students.getContent().stream()
                .filter(StudentEntity::isActive)
                .map(this::mapToResponseDTO)
                .collect(Collectors.toList());
    }

    public StudentResponseDTO getStudentById(String id)
    {
        StudentEntity student = studentRepository.findById(id)
                .orElseThrow(() -> new StudentNotFoundException("Student not found with id: " + id));

        if (!student.isActive())
        {
            throw new StudentNotFoundException("Student not found with id: " + id);
        }
        return mapToResponseDTO(student);
    }

    public List<StudentResponseDTO> getStudentsByBatch(String batchName)
    {
        batchRepository.findByBatchName(batchName)
                .orElseThrow(() -> new BatchNotFoundException("Batch not found: " + batchName));

        return studentRepository.findByBatchNameAndActiveTrue(batchName).stream()
                .map(this::mapToResponseDTO)
                .collect(Collectors.toList());
    }

    public StudentResponseDTO updateStudent(String id, StudentRequestDTO requestDTO)
    {
        StudentEntity student = studentRepository.findById(id)
                .orElseThrow(() -> new StudentNotFoundException("Student not found with id: " + id));

        if (!student.isActive())
        {
            throw new StudentNotFoundException("Student not found with id: " + id);
        }

        // Allow keeping same email, but block stealing another student's email
        if (!student.getEmail().equalsIgnoreCase(requestDTO.getEmail())
                && studentRepository.existsByEmail(requestDTO.getEmail()))
        {
            throw new DuplicateEmailException("Email '" + requestDTO.getEmail() + "' is already in use");
        }

        batchRepository.findByBatchName(requestDTO.getBatchName())
                .orElseThrow(() -> new BatchNotFoundException("Batch not found: " + requestDTO.getBatchName()));

        student.setName(requestDTO.getName());
        student.setEmail(requestDTO.getEmail());
        student.setBatchName(requestDTO.getBatchName());
        student.setPhoneNumber(requestDTO.getPhoneNumber());
        student.setAddress(requestDTO.getAddress());

        return mapToResponseDTO(studentRepository.save(student));
    }

    // Soft delete — marks student as inactive instead of removing from DB
    public void deleteStudent(String id)
    {
        StudentEntity student = studentRepository.findById(id)
                .orElseThrow(() -> new StudentNotFoundException("Student not found with id: " + id));

        if (!student.isActive())
        {
            throw new StudentNotFoundException("Student not found with id: " + id);
        }

        student.setActive(false);
        studentRepository.save(student);
    }

    public List<StudentResponseDTO> searchStudentByName(String name)
    {
        return studentRepository.findByNameContainingIgnoreCaseAndActiveTrue(name).stream()
                .map(this::mapToResponseDTO)
                .collect(Collectors.toList());
    }
}
