package com.EduTrack.Classroom.StudentManagementSystem.entity;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

@Document(collection = "students")
public class StudentEntity
{
    @Id
    private String id;

    private String name;

    private String email;

    private String batchname;

    public String getId()
    {
        return id;
    }

    public void setId(String id)
    {
        this.id = id;
    }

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

    public String getBatchname()
    {
        return batchname;
    }

    public void setBatchname(String batchname)
    {
        this.batchname = batchname;
    }
}
