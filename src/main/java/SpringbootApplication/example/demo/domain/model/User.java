package SpringbootApplication.example.demo.domain.model;

import SpringbootApplication.example.demo.domain.Enum.UserRole;
import jakarta.persistence.*;
import lombok.*;

import java.util.Set;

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
@NoArgsConstructor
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
    public UserRole role;

    @Column(nullable = false)
    private String password;

    @Column(nullable = false)
    private boolean active=true;





}
