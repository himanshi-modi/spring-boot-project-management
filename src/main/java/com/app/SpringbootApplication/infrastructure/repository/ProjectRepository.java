package com.app.SpringbootApplication.infrastructure.repository;

import com.app.SpringbootApplication.domain.Enum.ProjectStatus;
import com.app.SpringbootApplication.domain.model.Project;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ProjectRepository extends JpaRepository<Project, Long> {

    List<Project> findByStatus(ProjectStatus status);
}