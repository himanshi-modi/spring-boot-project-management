package SpringbootApplication.example.demo.api.controller;

import SpringbootApplication.example.demo.api.dto.LoginRequestDto;
import SpringbootApplication.example.demo.api.dto.LoginResponseDto;
import SpringbootApplication.example.demo.api.dto.SignupResponseDto;
import SpringbootApplication.example.demo.application.service.AuthService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;

    @PostMapping("/login")
    public ResponseEntity<LoginResponseDto> login( @RequestBody  LoginRequestDto loginRequestDto){
        return ResponseEntity.ok(authService.login(loginRequestDto));
    }

    public ResponseEntity<SignupResponseDto> signup(@RequestBody LoginRequestDto.SignupRequestDto signupRequestDto){
        return ResponseEntity.ok(authService.signup(signupRequestDto));
    }
}

