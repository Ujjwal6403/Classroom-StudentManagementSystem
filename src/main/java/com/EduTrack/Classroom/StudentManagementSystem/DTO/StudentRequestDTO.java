package com.EduTrack.Classroom.StudentManagementSystem.DTO;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;



public class StudentRequestDTO
{

    @NotBlank(message = "Name is required")
    private String name;

    @NotBlank(message = "Email is required")
    @Email(message = "Invalid email format")
    private String email;

    @NotBlank(message = "Batch name is required")
    private String batchName;

    public String getName()
    {
        return name;
    }

    public void setName(String name)
    {
        this.name = name;
    }

    public String getEmail()
    {
        return email;
    }

    public void setEmail(String email)
    {
        this.email = email;
    }

    public String getBatchName()
    {
        return batchName;
    }

    public  void setBatchName(String batchName)
    {
        this.batchName  = batchName;
    }

}
