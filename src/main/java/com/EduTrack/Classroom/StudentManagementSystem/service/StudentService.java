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
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service

public class StudentService
{

    @Autowired
    private StudentRepository studentRepository;


    @Autowired
    private BatchRepository batchRepository;

    public StudentResponseDTO createStudent(StudentRequestDTO requestDTO)
    {
        if (studentRepository.existsByEmail(requestDTO.getEmail()))
        {
            throw new DuplicateEmailException("Email already exists");
        }

        batchRepository.findByBatchName(requestDTO.getBatchName())
                .orElseThrow(() -> new BatchNotFoundException("Batch not found : " + requestDTO.getBatchName()));

       StudentEntity student = new StudentEntity();

       student.setName(requestDTO.getName());
       student.setEmail(requestDTO.getEmail());
       student.setBatchname(requestDTO.getBatchName());

       StudentEntity savedStudent = studentRepository.save(student);

       StudentResponseDTO responseDTO = new StudentResponseDTO();


       responseDTO.setId(savedStudent.getId());
       responseDTO.setName(savedStudent.getName());
        responseDTO.setEmail(savedStudent.getEmail());
        responseDTO.setBatchName(savedStudent.getBatchname());

       return responseDTO;
    }

    public List<StudentResponseDTO> getAllStudents()
    {
        List<StudentEntity> students = studentRepository.findAll();

        List<StudentResponseDTO> responceList = new ArrayList<>();

        for (StudentEntity student : students)
        {
            StudentResponseDTO responseDTO = new StudentResponseDTO();

            responseDTO.setId(student.getId());
            responseDTO.setName(student.getName());
            responseDTO.setEmail(student.getEmail());
            responseDTO.setBatchName(student.getBatchname());

            responceList.add(responseDTO);
        }
        return responceList;
    }

    public StudentResponseDTO getStudentById(String id)
    {
        StudentEntity student = studentRepository.findById(id)
                .orElseThrow(() -> new StudentNotFoundException("Student not found with id : " + id));


        StudentResponseDTO responseDTO = new StudentResponseDTO();

        responseDTO.setId(student.getId());
        responseDTO.setName(student.getName());
        responseDTO.setEmail(student.getEmail());
        responseDTO.setBatchName(student.getBatchname());

        return responseDTO;
    }

    public List<StudentResponseDTO> getStudentsByBatch(String batchName)
    {
        // Verify the batch exists first
        batchRepository.findByBatchName(batchName)
                .orElseThrow(() -> new BatchNotFoundException("Batch not found : " + batchName));

        List<StudentEntity> students = studentRepository.findByBatchname(batchName);

        List<StudentResponseDTO> responseList = new ArrayList<>();

        for (StudentEntity student : students)
        {
            StudentResponseDTO responseDTO = new StudentResponseDTO();

            responseDTO.setId(student.getId());
            responseDTO.setName(student.getName());
            responseDTO.setEmail(student.getEmail());
            responseDTO.setBatchName(student.getBatchname());

            responseList.add(responseDTO);
        }
        return responseList;
    }

    public StudentResponseDTO updateStudent(String id, StudentRequestDTO requestDTO)
    {
        StudentEntity student = studentRepository.findById(id)
                .orElseThrow(() -> new StudentNotFoundException("Student not found with id : " + id));

        // Check if the new email is already used by a different student
        if (!student.getEmail().equalsIgnoreCase(requestDTO.getEmail())
                && studentRepository.existsByEmail(requestDTO.getEmail()))
        {
            throw new DuplicateEmailException("Email '" + requestDTO.getEmail() + "' is already in use");
        }

        // Validate that the batch exists
        batchRepository.findByBatchName(requestDTO.getBatchName())
                .orElseThrow(() -> new BatchNotFoundException("Batch not found : " + requestDTO.getBatchName()));

        student.setName(requestDTO.getName());
        student.setEmail(requestDTO.getEmail());
        student.setBatchname(requestDTO.getBatchName());

        StudentEntity updatedStudent = studentRepository.save(student);

        StudentResponseDTO responseDTO = new StudentResponseDTO();

        responseDTO.setId(updatedStudent.getId());
        responseDTO.setName(updatedStudent.getName());
        responseDTO.setEmail(updatedStudent.getEmail());
        responseDTO.setBatchName(updatedStudent.getBatchname());

       return  responseDTO;
    }


    public void deleteStudent(String id)
    {
        if (!studentRepository.existsById(id))
        {
            throw new StudentNotFoundException("Student not found with id : " + id);
        }
        studentRepository.deleteById(id);
    }
}
