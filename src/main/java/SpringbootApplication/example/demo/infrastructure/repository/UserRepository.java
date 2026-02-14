package SpringbootApplication.example.demo.infrastructure.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import SpringbootApplication.example.demo.domain.model.User;

import java.util.Optional;

public interface UserRepository extends JpaRepository<User, Long> {

    Optional<User> findByEmail(String email);
    Optional<User> findByName();
}
