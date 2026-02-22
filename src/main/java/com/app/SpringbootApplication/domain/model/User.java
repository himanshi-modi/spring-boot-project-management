package com.app.SpringbootApplication.domain.model;

import com.app.SpringbootApplication.domain.Enum.UserRole;
import jakarta.persistence.*;
import lombok.*;
import org.springframework.security.core.GrantedAuthority;

import java.util.Collection;
import java.util.List;

//
//import SpringbootApplication.example.demo.domain.Enum.Role;
//import jakarta.persistence.*;
//
//import java.util.Set;
//
@Builder
@Getter
@Setter
@Entity
@RequiredArgsConstructor
@AllArgsConstructor

@Table(
        name = "users"
)
public class User {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String name;

    @Column(unique = true , nullable = false)
    private String email;


    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private UserRole role;

    @Column(nullable = false)
    private String password;

    @Column(nullable = false)
    private boolean active=true;


    public Collection<? extends GrantedAuthority> getAuthorities() {
        return List.of();
    }
}
