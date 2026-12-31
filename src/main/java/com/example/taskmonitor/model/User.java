package com.example.taskmonitor.model;

//import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonIgnore;
import lombok.Data;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.Id;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.mongodb.core.mapping.Document;


import java.time.Instant;

//this lombok Data makes the setters and getters of every field available (e.g getEmail(), setEmail())
@Data
@Document("users")
public class User {

    @Id
    private String id;
    private String fullName;
    private String email;
    private String role = "USER";

    @JsonIgnore
    private String password;

    @CreatedDate
    private Instant createdAt;

    @LastModifiedDate
    private Instant updatedAt;
}
