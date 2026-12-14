package tictactoe.game.web.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import tictactoe.game.web.model.User;

public interface UserRepository extends JpaRepository<User, Long> {

	Optional<User> findByUsername(String username);

	boolean existsByUsername(String username);

	Optional<User> findByGoogleId(String googleId);
}
