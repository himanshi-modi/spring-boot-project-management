package SpringbootApplication.example.demo.domain.model;

import SpringbootApplication.example.demo.domain.Enum.TimeEntryStatus;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Getter
@Setter
@Entity
@Table(name="time_entries")
public class TimeEntry {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private LocalDate date;

    @Column(nullable = false)
    private Double hoursWorked;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private TimeEntryStatus status;


    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name="user_id" ,nullable = false)
    private User user;

    @ManyToOne (fetch = FetchType.LAZY)
    @JoinColumn(name="project_id" , nullable = false)
    private Project project;

    @PrePersist
    private void onCreate(){
        this.createdAt=LocalDateTime.now();
        this.status= TimeEntryStatus.PENDING;
    }
}
