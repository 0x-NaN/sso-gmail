package com.oxnan.backend.repo;

import com.oxnan.backend.model.User;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.Optional;

public interface UserRepo extends MongoRepository<User, String>
{
    Optional<User> findByEmail(String Email);
}