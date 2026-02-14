package SpringbootApplication.example.demo.infrastructure.repository;

import SpringbootApplication.example.demo.domain.Enum.ProjectStatus;
import SpringbootApplication.example.demo.domain.model.Project;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ProjectRepository extends JpaRepository<Project, Long> {

    List<Project> findByStatus(ProjectStatus status);
}