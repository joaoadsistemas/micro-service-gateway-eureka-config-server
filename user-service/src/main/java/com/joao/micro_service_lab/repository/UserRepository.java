package com.joao.micro_service_lab.repository;

import com.joao.micro_service_lab.model.User;
import org.springframework.data.mongodb.repository.MongoRepository;

public interface UserRepository extends MongoRepository<User, String> {
}
