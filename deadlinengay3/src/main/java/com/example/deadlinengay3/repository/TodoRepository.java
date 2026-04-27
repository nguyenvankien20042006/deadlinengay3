package com.example.deadlinengay3.repository;

import com.example.deadlinengay3.entity.Todo;
import org.springframework.data.jpa.repository.JpaRepository;

public interface TodoRepository extends JpaRepository<Todo, Long> {
}
