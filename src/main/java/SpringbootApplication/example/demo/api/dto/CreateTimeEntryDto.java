package SpringbootApplication.example.demo.api.dto;


import lombok.Getter;
import lombok.Setter;

import java.time.LocalDate;

@Getter
@Setter

public class CreateTimeEntryDto {
    private Long userId;          // ID of the employee creating entry
    private Long projectId;       // ID of the project
    private LocalDate date;       // work date
    private Double hoursWorked;   // number of hours
    private String description;
}
