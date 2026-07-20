package com.EduTrack.Classroom.StudentManagementSystem.controller;

import com.EduTrack.Classroom.StudentManagementSystem.DTO.StudentRequestDTO;
import com.EduTrack.Classroom.StudentManagementSystem.DTO.StudentResponseDTO;
import com.EduTrack.Classroom.StudentManagementSystem.Responce.ApiResponse;
import com.EduTrack.Classroom.StudentManagementSystem.service.StudentService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/students")
@Tag(name = "Student", description = "APIs for managing students")
public class StudentController
{
    @Autowired
    private StudentService studentService;

    @PostMapping
    @Operation(summary = "Create a new student")
    public ResponseEntity<ApiResponse<StudentResponseDTO>> createStudent(@Valid @RequestBody StudentRequestDTO requestDTO)
    {
        StudentResponseDTO responseDTO = studentService.createStudent(requestDTO);
        return ResponseEntity.ok(ApiResponse.success("Student created successfully", responseDTO));
    }

    @GetMapping
    @Operation(summary = "Get all students")
    public ResponseEntity<ApiResponse<List<StudentResponseDTO>>> getAllStudents()
    {
        List<StudentResponseDTO> students = studentService.getAllStudents();
        return ResponseEntity.ok(ApiResponse.success("Students fetched successfully", students));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get a student by ID")
    public ResponseEntity<ApiResponse<StudentResponseDTO>> getStudentById(@PathVariable String id)
    {
        StudentResponseDTO student = studentService.getStudentById(id);
        return ResponseEntity.ok(ApiResponse.success("Student fetched successfully", student));
    }

    @GetMapping("/batch/{batchName}")
    @Operation(summary = "Get all students belonging to a specific batch")
    public ResponseEntity<ApiResponse<List<StudentResponseDTO>>> getStudentsByBatch(@PathVariable String batchName)
    {
        List<StudentResponseDTO> students = studentService.getStudentsByBatch(batchName);
        return ResponseEntity.ok(ApiResponse.success("Students fetched successfully for batch: " + batchName, students));
    }

    @PutMapping("/{id}")
    @Operation(summary = "Update a student by ID")
    public ResponseEntity<ApiResponse<StudentResponseDTO>> updateStudent(@PathVariable String id,
                                                                          @Valid @RequestBody StudentRequestDTO requestDTO)
    {
        StudentResponseDTO student = studentService.updateStudent(id, requestDTO);
        return ResponseEntity.ok(ApiResponse.success("Student updated successfully", student));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Delete a student by ID")
    public ResponseEntity<ApiResponse<Void>> deleteStudent(@PathVariable String id)
    {
        studentService.deleteStudent(id);
        return ResponseEntity.ok(ApiResponse.success("Student deleted successfully", null));
    }
}
