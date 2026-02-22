package com.app.SpringbootApplication.api.dto;

import com.app.SpringbootApplication.domain.Enum.UserRole;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class LoginRequestDto {
    private String email;
    private String password;


}
