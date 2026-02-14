package SpringbootApplication.example.demo.application.service;


import SpringbootApplication.example.demo.domain.model.User;
import SpringbootApplication.example.demo.api.dto.LoginRequestDto;
import SpringbootApplication.example.demo.api.dto.LoginResponseDto;
import SpringbootApplication.example.demo.api.dto.SignupResponseDto;
import SpringbootApplication.example.demo.infrastructure.repository.UserRepository;
import SpringbootApplication.example.demo.infrastructure.security.AuthUtil;
import lombok.RequiredArgsConstructor;
import org.modelmapper.ModelMapper;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final UserRepository userRepository;
    private final AuthUtil authUtil;
    private final AuthenticationManager authenticationManager;
    private final ModelMapper modelMapper;
    private final PasswordEncoder passwordEncoder;
    public LoginResponseDto login(LoginRequestDto loginRequestDto) {
        Authentication authenticationToken=new UsernamePasswordAuthenticationToken(loginRequestDto.getEmail(),loginRequestDto.getPassword());
        Authentication authentication=authenticationManager.authenticate(authenticationToken);

        User user= (User) authentication.getPrincipal();

        String jwtToken=authUtil.generateJwtToken(user);

        return new LoginResponseDto(user.getId() ,user.getEmail(),jwtToken);


    }

    @PreAuthorize("hasRole('ADMIN')")
    public SignupResponseDto signup( LoginRequestDto.SignupRequestDto signupRequestDto) {


        userRepository.findByEmail(signupRequestDto.getEmail()).ifPresent(u->{throw new RuntimeException("User already exists");});

        User user = User.builder()
                .name("Unknown") // or signupRequestDto.getName() if you added name to DTO
                .email(signupRequestDto.getEmail())
                .password(passwordEncoder.encode(signupRequestDto.getPassword()))
                .role(signupRequestDto.getRole())
                .active(true)
                .build();
        User savedUser=userRepository.save(user);
        return modelMapper.map(savedUser,SignupResponseDto.class);

    }
}
