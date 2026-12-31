package com.example.taskmonitor.repository;

import com.example.taskmonitor.model.User;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.data.mongodb.repository.Query;

import java.util.List;
import java.util.Optional;

public interface UserRepository extends MongoRepository<User, String> {

    Optional<User> findByEmail(String email);

    @Query("{ 'role': 'ADMIN' }")
    List<User> findAllAdmins();
}
