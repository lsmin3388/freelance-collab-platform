package team3.freelance.data.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import team3.freelance.domain.model.account.User;

import java.util.Optional;

/** 사용자 저장소 (Added) */
public interface UserRepository extends JpaRepository<User, Long> {
    Optional<User> findByEmail(String email);
}
