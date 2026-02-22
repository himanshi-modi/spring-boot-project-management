package com.app.SpringbootApplication.application.service;
import com.app.SpringbootApplication.api.dto.CreateTimeEntryDto;
import com.app.SpringbootApplication.application.exception.ResourceNotFoundException;
import com.app.SpringbootApplication.domain.Enum.TimeEntryStatus;
import com.app.SpringbootApplication.domain.Enum.UserRole;
import com.app.SpringbootApplication.domain.model.Project;
import com.app.SpringbootApplication.domain.model.TimeEntry;
import com.app.SpringbootApplication.domain.model.User;
import com.app.SpringbootApplication.infrastructure.repository.ProjectRepository;
import com.app.SpringbootApplication.infrastructure.repository.TimeEntryRepository;
import com.app.SpringbootApplication.infrastructure.repository.UserRepository;
import com.app.SpringbootApplication.application.exception.InValidTimeEntryException;
import com.app.SpringbootApplication.application.exception.UnauthorizedException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Service;

import java.time.LocalDate;

@Service
@RequiredArgsConstructor
@Slf4j
public class TimeEntryService {

    private final UserRepository userRepository;
    private final ProjectRepository projectRepository;
    private final ModelMapper modelMapper;
    private final TimeEntryRepository timeEntryRepository;

    public TimeEntry createDraftEntry(CreateTimeEntryDto timeEntryDto)  throws Exception{

        User user=userRepository.findById(timeEntryDto.getUserId()).orElseThrow(()-> new RuntimeException("User not found") );
        Project project=projectRepository.findById(timeEntryDto.getProjectId()).orElseThrow(()-> new RuntimeException("Project not found"));

        if(!user.isActive()){

            log.warn("Inactive user {} tried to create time entry", user.getId());
            throw new ResourceNotFoundException("User must be active!");
        }
        if(timeEntryDto.getHoursWorked()<=0){
            throw new InValidTimeEntryException("Hours Worked must be in positive");
        }
        if(timeEntryDto.getDate().isAfter(LocalDate.now())){
            throw new InValidTimeEntryException("Date must not be in future");
        }
        TimeEntry entry= modelMapper.map(timeEntryDto , TimeEntry.class);
        entry.setUser(user);
        entry.setProject(project);
        entry.setStatus(TimeEntryStatus.PENDING);
        log.info("Creating draft time entry for user {} on project {} with {} hours",
                user.getId(), project.getId(), timeEntryDto.getHoursWorked());
        timeEntryRepository.save(entry);
        return entry;

    }
    public TimeEntry submitTimeEntry(User currentUser , Long timeEntryId) throws Exception {
        TimeEntry entry=timeEntryRepository.findById(timeEntryId).orElseThrow(()-> new RuntimeException("iD NOT VALID!"));
        if(!currentUser.equals(entry.getUser())){
            log.warn("User {} tried to submit time entry {} not owned by them", currentUser.getId(), timeEntryId);
            throw new ResourceNotFoundException("You are not the owner of this time entry");
        }
        if(entry.getStatus()!=TimeEntryStatus.PENDING){
            throw new InValidTimeEntryException("Only pending entries can be submitted");
        }
        entry.setStatus(TimeEntryStatus.SUBMITTED);
        timeEntryRepository.save(entry);
        log.info("User {} submitting time entry {}", currentUser.getId(), timeEntryId);
        return entry;
    }
    public TimeEntry approveTimeEntry(User currentUser,Long timeEntryId) throws Exception{
        TimeEntry entry=timeEntryRepository.findById(timeEntryId).orElseThrow(()-> new RuntimeException("Time Entry not found"));
        log.info("Manager {} approving time entry {}",currentUser.getId() , timeEntryId);
        if(currentUser.getRole()!= UserRole.MANAGER){
            log.warn("Non-manager {} tried to approve the time entry {} ",currentUser.getId(),timeEntryId);
            throw new ResourceNotFoundException("You cannot approve the time Entry");

        }
        if(entry.getStatus()!=TimeEntryStatus.SUBMITTED){
            log.warn("Time entry {} in invalid state {} for approval", timeEntryId, entry.getStatus());
            throw new InValidTimeEntryException("Only submitted entries can be approved");
        }
        entry.setStatus(TimeEntryStatus.APPROVED);
        timeEntryRepository.save(entry);
        log.info("Time entry {} approved successfully by manager {}", timeEntryId, currentUser.getId());
        return entry;
    }
    public TimeEntry rejectTimeEntry( User currentUser, Long timeEntryId) throws Exception{
        TimeEntry entry = timeEntryRepository.findById(timeEntryId)
                .orElseThrow(()->new ResourceNotFoundException("Time Entry not found"));

        if (currentUser.getRole() != UserRole.MANAGER) {
            log.warn("Non-manager {} tried to reject time entry {}", currentUser.getId(), timeEntryId);
            throw new UnauthorizedException("Only managers can reject time entries");
        }

        if (entry.getStatus() != TimeEntryStatus.SUBMITTED) {
            throw new InValidTimeEntryException("Only submitted entries can be rejected");
        }

        entry.setStatus(TimeEntryStatus.REJECTED);
        log.info("Manager {} rejecting time entry {}", currentUser.getId(), timeEntryId);
        timeEntryRepository.save(entry);

        return entry;
    }
}
