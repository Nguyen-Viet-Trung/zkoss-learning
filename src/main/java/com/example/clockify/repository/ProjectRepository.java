package com.example.clockify.repository;

import com.example.clockify.entity.Project;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ProjectRepository extends JpaRepository<Project, Long> {

    // Tìm tất cả project đang active
    List<Project> findByIsActiveTrue();

    // Tìm project theo tên (chứa keyword)
    Page<Project> findByNameContainingIgnoreCase(String keyword, Pageable pageable);

    Page<Project> findAll(Pageable pageable);
}

