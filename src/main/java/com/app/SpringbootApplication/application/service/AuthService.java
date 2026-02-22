package com.app.SpringbootApplication.application.service;


import com.app.SpringbootApplication.api.dto.SignupRequestDto;
import com.app.SpringbootApplication.application.exception.UserAlreadyExistsException;
import com.app.SpringbootApplication.domain.Enum.UserRole;
import com.app.SpringbootApplication.domain.model.User;
import com.app.SpringbootApplication.api.dto.LoginRequestDto;
import com.app.SpringbootApplication.api.dto.LoginResponseDto;
import com.app.SpringbootApplication.api.dto.SignupResponseDto;
import com.app.SpringbootApplication.infrastructure.repository.UserRepository;
import com.app.SpringbootApplication.infrastructure.security.AuthUtil;
import com.app.SpringbootApplication.infrastructure.security.CustomUserDetails;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.modelmapper.ModelMapper;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
@Slf4j
public class AuthService {

    private final UserRepository userRepository;
    private final AuthUtil authUtil;
    private final AuthenticationManager authenticationManager;
    private final ModelMapper modelMapper;
    private final PasswordEncoder passwordEncoder;
    public LoginResponseDto login(LoginRequestDto loginRequestDto) {
        Authentication authenticationToken=new UsernamePasswordAuthenticationToken(loginRequestDto.getEmail(),loginRequestDto.getPassword());
        Authentication authentication=authenticationManager.authenticate(authenticationToken);

        CustomUserDetails customUserDetails = (CustomUserDetails) authentication.getPrincipal();
        User user = customUserDetails.getUser();

        String jwtToken=authUtil.generateJwtToken(user);
        log.info("User {} successfully logged in", user.getEmail());
        return new LoginResponseDto(user.getId() ,user.getEmail(),jwtToken);


    }


    public SignupResponseDto signup(SignupRequestDto signupRequestDto) throws UserAlreadyExistsException {


        if (userRepository.existsByEmail(signupRequestDto.getEmail())){
            throw new UserAlreadyExistsException("User already exists");
        }

        User user = User.builder()
                .name("Unknown") // or signupRequestDto.getName() if you added name to DTO
                .email(signupRequestDto.getEmail())
                .password(passwordEncoder.encode(signupRequestDto.getPassword()))
                .role(UserRole.ADMIN)
                .active(true)
                .build();
        User savedUser=userRepository.save(user);
        return modelMapper.map(savedUser,SignupResponseDto.class);

    }
}
