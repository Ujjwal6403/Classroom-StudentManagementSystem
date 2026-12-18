package com.EduTrack.Classroom.StudentManagementSystem.controller;

import com.EduTrack.Classroom.StudentManagementSystem.DTO.StudentRequestDTO;
import com.EduTrack.Classroom.StudentManagementSystem.DTO.StudentResponseDTO;
import com.EduTrack.Classroom.StudentManagementSystem.response.ApiResponse;
import com.EduTrack.Classroom.StudentManagementSystem.service.StudentService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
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
    @PreAuthorize("hasRole('ADMIN')")   // only ROLE_ADMIN can create
    @Operation(summary = "Create a new student")
    public ResponseEntity<ApiResponse<StudentResponseDTO>> createStudent(@Valid @RequestBody StudentRequestDTO requestDTO)
    {
        StudentResponseDTO responseDTO = studentService.createStudent(requestDTO);
        return ResponseEntity.ok(ApiResponse.success("Student created successfully", responseDTO));
    }

    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'USER')")   // both roles can read
    @Operation(summary = "Get all students with pagination and sorting")
    public ResponseEntity<ApiResponse<List<StudentResponseDTO>>> getAllStudents(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "name") String sortBy,
            @RequestParam(defaultValue = "asc") String direction)
    {
        List<StudentResponseDTO> students = studentService.getAllStudents(page, size, sortBy, direction);
        return ResponseEntity.ok(ApiResponse.success("Students fetched successfully", students));
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'USER')")
    @Operation(summary = "Get a student by ID")
    public ResponseEntity<ApiResponse<StudentResponseDTO>> getStudentById(@PathVariable String id)
    {
        StudentResponseDTO student = studentService.getStudentById(id);
        return ResponseEntity.ok(ApiResponse.success("Student fetched successfully", student));
    }

    @GetMapping("/batch/{batchName}")
    @PreAuthorize("hasAnyRole('ADMIN', 'USER')")
    @Operation(summary = "Get all students belonging to a specific batch")
    public ResponseEntity<ApiResponse<List<StudentResponseDTO>>> getStudentsByBatch(@PathVariable String batchName)
    {
        List<StudentResponseDTO> students = studentService.getStudentsByBatch(batchName);
        return ResponseEntity.ok(ApiResponse.success("Students fetched successfully for batch: " + batchName, students));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")   // only ROLE_ADMIN can update
    @Operation(summary = "Update a student by ID")
    public ResponseEntity<ApiResponse<StudentResponseDTO>> updateStudent(@PathVariable String id,
                                                                          @Valid @RequestBody StudentRequestDTO requestDTO)
    {
        StudentResponseDTO student = studentService.updateStudent(id, requestDTO);
        return ResponseEntity.ok(ApiResponse.success("Student updated successfully", student));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")   // only ROLE_ADMIN can delete
    @Operation(summary = "Delete a student by ID")
    public ResponseEntity<ApiResponse<Void>> deleteStudent(@PathVariable String id)
    {
        studentService.deleteStudent(id);
        return ResponseEntity.ok(ApiResponse.success("Student deleted successfully", null));
    }

    @GetMapping("/search")
    @PreAuthorize("hasAnyRole('ADMIN', 'USER')")
    @Operation(summary = "Search students by name")
    public ResponseEntity<ApiResponse<List<StudentResponseDTO>>> searchStudentByName(@RequestParam String name)
    {
        List<StudentResponseDTO> students = studentService.searchStudentByName(name);
        return ResponseEntity.ok(ApiResponse.success("Students fetched successfully", students));
    }
}
