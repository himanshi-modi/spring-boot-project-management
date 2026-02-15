package SpringbootApplication.example.demo.application.service;

import SpringbootApplication.example.demo.api.dto.CreateTimeEntryDto;
import SpringbootApplication.example.demo.application.Exception.InValidTimeEntryException;
import SpringbootApplication.example.demo.application.Exception.ResourceNotFoundException;
import SpringbootApplication.example.demo.application.Exception.UnauthorizedException;
import SpringbootApplication.example.demo.domain.Enum.TimeEntryStatus;
import SpringbootApplication.example.demo.domain.Enum.UserRole;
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

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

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
    @Test
    public void submitTimeEntry_whenOwnerAndStatusIsPending_thenStatusBecomesSubmitted() throws Exception {
        User currentUser= new User();
        TimeEntry timeEntry=new TimeEntry();
        timeEntry.setId(1L);
        timeEntry.setStatus(TimeEntryStatus.PENDING);
        timeEntry.setUser(currentUser);

        when(timeEntryRepository.findById(1L)).thenReturn(Optional.of(timeEntry));
        TimeEntry result=timeEntryService.submitTimeEntry(currentUser, timeEntry.getId());
        assertNotNull(result);
        assertEquals(TimeEntryStatus.SUBMITTED,result.getStatus());

        assertEquals(currentUser,result.getUser());
        verify(timeEntryRepository).save(any(TimeEntry.class));


    }
    @Test
    public void submitTimeEntry_whenNonOwnerTriesTo_Submit() throws Exception {
        User currentUser=new User();       // we got the non owner user from the input in method
        User ownerCurrentUser=new User();
        TimeEntry timeEntry= new TimeEntry();
        timeEntry.setId(2L);
        timeEntry.setStatus(TimeEntryStatus.PENDING);
        timeEntry.setUser(ownerCurrentUser);

        when(timeEntryRepository.findById(2L)).thenReturn(Optional.of(timeEntry));

        UnauthorizedException ex = assertThrows(UnauthorizedException.class, () -> {
            timeEntryService.submitTimeEntry(currentUser, timeEntry.getId());
        });

        assertEquals("You are not the owner of this time entry", ex.getMessage());

        verify(timeEntryRepository,never()).save(any(TimeEntry.class));

    }

    @Test
    public void submitTimeEntry_whenStatusisNotPending_thenThrowException(){
        User currentUser=new User();
        TimeEntry timeEntry= new TimeEntry();
        timeEntry.setId(3L);

        timeEntry.setStatus(TimeEntryStatus.SUBMITTED);
        timeEntry.setUser(currentUser);

        when(timeEntryRepository.findById(3L)).thenReturn(Optional.of(timeEntry));

        InValidTimeEntryException ex=assertThrows(InValidTimeEntryException.class,()->{
            timeEntryService.submitTimeEntry(currentUser,timeEntry.getId());
        });

        assertEquals("Only pending entries can be submitted",ex.getMessage());

        verify(timeEntryRepository,never()).save(any(TimeEntry.class));
    }
    @Test
    public void approvedEntry_whenOwnerAndStatusIsSubmitted_thenStatusBecomesApproved() throws Exception {

        User currentUser= new User();
        currentUser.setRole(UserRole.MANAGER);
        TimeEntry timeEntry= new TimeEntry();
        timeEntry.setId(2L);

        timeEntry.setStatus(TimeEntryStatus.SUBMITTED);
        timeEntry.setUser(currentUser);
        when(timeEntryRepository.findById(2L)).thenReturn(Optional.of(timeEntry));
        TimeEntry result= timeEntryService.approveTimeEntry(currentUser,timeEntry.getId());

        assertNotNull(result);
        assertEquals(TimeEntryStatus.APPROVED,result.getStatus());

        verify(timeEntryRepository).save(any(TimeEntry.class));

    }
    @Test
    public void approveTimeEntry_whenNonManagerTriesToApprove_thenthrowException() throws Exception {
        User currentUser=new User();
        currentUser.setRole(UserRole.EMPLOYEE);// we got the non owner user from the input in method
        User managerCurrentUser=new User();
        managerCurrentUser.setRole(UserRole.MANAGER);
        TimeEntry timeEntry= new TimeEntry();
        timeEntry.setId(2L);
        timeEntry.setStatus(TimeEntryStatus.SUBMITTED);
        timeEntry.setUser(currentUser);

        when(timeEntryRepository.findById(2L)).thenReturn(Optional.of(timeEntry));

        UnauthorizedException ex = assertThrows(UnauthorizedException.class, () -> {
            timeEntryService.approveTimeEntry(currentUser, timeEntry.getId());
        });

        assertEquals("You cannot approve the time Entry", ex.getMessage());

        verify(timeEntryRepository,never()).save(any(TimeEntry.class));

    }

    @Test
    public void approveTimeEntry_whenStatusisNotSubmitted_thenThrowException(){
        User currentUser=new User();
        currentUser.setRole(UserRole.MANAGER);
        TimeEntry timeEntry= new TimeEntry();
        timeEntry.setId(3L);

        timeEntry.setStatus(TimeEntryStatus.PENDING);
        timeEntry.setUser(currentUser);

        when(timeEntryRepository.findById(3L)).thenReturn(Optional.of(timeEntry));

        InValidTimeEntryException ex=assertThrows(InValidTimeEntryException.class,()->{
            timeEntryService.approveTimeEntry(currentUser,timeEntry.getId());
        });

        assertEquals("Only submitted entries can be approved",ex.getMessage());

        verify(timeEntryRepository,never()).save(any(TimeEntry.class));
    }

    @Test
    public void rejectTimeEntry_whenManagerAndStatusIsSubmitted_thenStatusBecomesRejected() throws Exception {
        User currentUser= new User();
        currentUser.setRole(UserRole.MANAGER);

        TimeEntry timeEntry= new TimeEntry();
        timeEntry.setId(4L);
        timeEntry.setStatus(TimeEntryStatus.SUBMITTED);

        when(timeEntryRepository.findById(4L)).thenReturn(Optional.of(timeEntry));

        TimeEntry result=timeEntryService.rejectTimeEntry(currentUser,timeEntry.getId());

        assertNotNull(result);
        assertEquals(TimeEntryStatus.REJECTED,result.getStatus());
        verify(timeEntryRepository).save(any(TimeEntry.class));
    }

    @Test
    public void rejectTimeEntry_whenNonManagerTriesToRejectTheTimeEntry_throwUnauthorizedException(){

        User currentUser= new User();
        currentUser.setRole(UserRole.EMPLOYEE);

        TimeEntry timeEntry=new TimeEntry();
        timeEntry.setId(2L);

        when(timeEntryRepository.findById(2L)).thenReturn(Optional.of(timeEntry));

        UnauthorizedException ex= assertThrows(UnauthorizedException.class,()->{
            timeEntryService.rejectTimeEntry(currentUser,timeEntry.getId());
        });

        assertEquals("Only managers can reject time entries",ex.getMessage());
        verify(timeEntryRepository,never()).save(any(TimeEntry.class));

    }
    @Test
    public void rejectTimeEntry_whenStatusIsNotSubmiited_thenThrowInvalidTimeEntry(){
        User currentUser=new User();
        currentUser.setRole(UserRole.MANAGER);
        TimeEntry timeEntry= new TimeEntry();
        timeEntry.setId(3L);

        timeEntry.setStatus(TimeEntryStatus.PENDING);
        timeEntry.setUser(currentUser);

        when(timeEntryRepository.findById(3L)).thenReturn(Optional.of(timeEntry));

        InValidTimeEntryException ex=assertThrows(InValidTimeEntryException.class,()->{
            timeEntryService.rejectTimeEntry(currentUser,timeEntry.getId());
        });

        assertEquals("Only submitted entries can be rejected",ex.getMessage());

        verify(timeEntryRepository,never()).save(any(TimeEntry.class));

    }
    @Test
    public void rejectTimeEntry_whenTimeEntryNotFound_thenThrowResourceNotFoundException(){
        User currentUser=new User();
        currentUser.setRole(UserRole.MANAGER);

        TimeEntry timeEntry=new TimeEntry();
        timeEntry.setId(2L);

        when(timeEntryRepository.findById(2L)).thenReturn(Optional.empty());

        ResourceNotFoundException ex= assertThrows(ResourceNotFoundException.class,()->{
            timeEntryService.rejectTimeEntry(currentUser,timeEntry.getId());
        });

        assertEquals("Time Entry not found",ex.getMessage());

        verify(timeEntryRepository,never()).save(any(TimeEntry.class));
    }


}

