package SpringbootApplication.example.demo.infrastructure.repository;

import SpringbootApplication.example.demo.domain.Enum.TimeEntryStatus;
import SpringbootApplication.example.demo.domain.model.TimeEntry;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.util.List;

public interface TimeEntryRepository extends JpaRepository<TimeEntry, Long> {
    List<TimeEntry> findByUserId(Long userId);

    List<TimeEntry> findByProjectId(Long projectId);

    List<TimeEntry> findByStatus(TimeEntryStatus status);

    List<TimeEntry> findByUserIdAndDate(Long userId, LocalDate date);
}