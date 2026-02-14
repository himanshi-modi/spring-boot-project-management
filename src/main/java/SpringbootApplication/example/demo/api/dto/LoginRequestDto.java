package SpringbootApplication.example.demo.api.dto;

import SpringbootApplication.example.demo.domain.Enum.UserRole;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class LoginRequestDto {
    private String email;
    private String password;

    @Getter
    @Setter
    public static class SignupRequestDto {
        private String email;
        private String password;
        private UserRole role;
    }
}
