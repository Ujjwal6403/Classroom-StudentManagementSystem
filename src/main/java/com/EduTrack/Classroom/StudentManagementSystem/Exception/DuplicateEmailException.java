package com.EduTrack.Classroom.StudentManagementSystem.Exception;

public class DuplicateEmailException extends RuntimeException
{
    public DuplicateEmailException(String message)
    {
        super(message);
    }
}
