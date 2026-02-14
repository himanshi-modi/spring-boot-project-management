package SpringbootApplication.example.demo.domain.model;

import SpringbootApplication.example.demo.domain.Enum.ProjectStatus;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Set;

@Getter
@Setter
@Entity
@Table(name="projects")
public class Project {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String name;

    @Column(nullable = true)
    private String description;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private ProjectStatus status;

    @Column(nullable = false)
    private LocalDate startDate;


    private LocalDate endDate;

    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt=LocalDateTime.now();



    @PrePersist
    protected void onCreate() {
        this.createdAt = LocalDateTime.now();
        this.status = ProjectStatus.CREATED;
    }
}
