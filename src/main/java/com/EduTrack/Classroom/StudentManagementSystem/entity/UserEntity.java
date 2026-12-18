package com.EduTrack.Classroom.StudentManagementSystem.entity;

import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Document(collection = "users")
public class UserEntity
{
    @Id
    private String id;

    @Indexed(unique = true)   // ensures no duplicate usernames in MongoDB
    private String username;

    private String password;  // stored as BCrypt hash, never plain text

    private String role;      // "ROLE_ADMIN" or "ROLE_USER"
}
