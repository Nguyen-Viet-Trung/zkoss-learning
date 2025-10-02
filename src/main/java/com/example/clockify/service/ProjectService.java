package com.example.clockify.service;

import com.example.clockify.entity.Project;
import com.example.clockify.repository.ProjectRepository;
import lombok.RequiredArgsConstructor;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.util.List;

import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional
public class ProjectService {

    private final ProjectRepository projectRepository;

    public List<Project> getAllProjects() {
        return projectRepository.findAll();
    }

    public Page<Project> getAllProjectsPagination(Pageable pageable) {
        return projectRepository.findAll(pageable);
    }

    public Project getProjectById(Long id) {
        return projectRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy project id=" + id));
    }

    public Page<Project> searchProjectsByName(String keyword, Pageable pageable) {
        return projectRepository.findByNameContainingIgnoreCase(keyword, pageable);
    }

    public List<Project> getActiveProjects() {
        return projectRepository.findByIsActiveTrue();
    }

    public Project createProject(Project project) {
        return projectRepository.save(project);
    }

    public Project updateProject(Long id, Project updatedProject) {
        return projectRepository.findById(id)
                .map(project -> {
                    project.setName(updatedProject.getName());
                    project.setDescription(updatedProject.getDescription());
                    project.setIsActive(updatedProject.getIsActive());
                    project.setUpdatedAt(java.time.LocalDateTime.now());
                    return projectRepository.save(project);
                })
                .orElseThrow(() -> new RuntimeException("Không tìm thấy project id=" + id));
    }

    public void deleteProject(Long id) {
        projectRepository.deleteById(id);
    }
}
