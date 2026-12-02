package com.example.pr6api.repository;

import com.example.pr6api.entity.Application;
import com.example.pr6api.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ApplicationRepository extends JpaRepository<Application, Long> {
    List<Application> findByUser(User user);
}
