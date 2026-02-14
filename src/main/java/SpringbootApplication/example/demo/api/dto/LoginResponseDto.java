package SpringbootApplication.example.demo.api.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;



@Getter
@Setter
@AllArgsConstructor
public class LoginResponseDto {
    private Long id;
    private String email;
    private String jwtToken;

}


