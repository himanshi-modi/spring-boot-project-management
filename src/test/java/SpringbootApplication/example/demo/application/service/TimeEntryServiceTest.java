package SpringbootApplication.example.demo.application.service;

import SpringbootApplication.example.demo.api.dto.CreateTimeEntryDto;
import SpringbootApplication.example.demo.domain.Enum.TimeEntryStatus;
import SpringbootApplication.example.demo.domain.model.Project;
import SpringbootApplication.example.demo.domain.model.TimeEntry;
import SpringbootApplication.example.demo.domain.model.User;
import SpringbootApplication.example.demo.infrastructure.repository.ProjectRepository;
import SpringbootApplication.example.demo.infrastructure.repository.TimeEntryRepository;
import SpringbootApplication.example.demo.infrastructure.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.modelmapper.ModelMapper;
import org.mockito.MockitoAnnotations;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.time.LocalDate;
import java.util.Optional;

public class TimeEntryServiceTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private ProjectRepository projectRepository;

    @Mock
    private TimeEntryRepository timeEntryRepository;

    @Mock
    private ModelMapper modelMapper;

    @InjectMocks
    private TimeEntryService timeEntryService;

    @BeforeEach
    void setUP(){
        MockitoAnnotations.openMocks(this);
    }
    @Test
    public void createDraftEntryTest() throws Exception {
        User user= new User();
        user.setId(1L);
        user.setActive(true);

        Project project= new Project();
        project.setId(1L);


        CreateTimeEntryDto dto = new CreateTimeEntryDto();
        dto.setUserId(1L);
        dto.setProjectId(10L);
        dto.setDate(LocalDate.now());
        dto.setHoursWorked(8.0);
        dto.setDescription("Worked on backend");

        when(userRepository.findById(1l)).thenReturn(Optional.of(user));
        when(projectRepository.findById(10L)).thenReturn(Optional.of(project));

        TimeEntry mappedEntry=new TimeEntry();
        when(modelMapper.map(dto,TimeEntry.class)).thenReturn(mappedEntry);

        TimeEntry result=timeEntryService.createDraftEntry(dto);
        assertNotNull(result);
        assertEquals(TimeEntryStatus.PENDING, result.getStatus());

        assertEquals(user, result.getUser());
        assertEquals(project, result.getProject());

        verify(timeEntryRepository).save(any(TimeEntry.class));


    }
}
