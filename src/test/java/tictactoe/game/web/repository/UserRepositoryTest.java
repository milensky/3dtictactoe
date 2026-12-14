package tictactoe.game.web.repository;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jdbc.test.autoconfigure.AutoConfigureTestDatabase;
import org.springframework.dao.DataIntegrityViolationException;

import tictactoe.game.web.model.User;

/** Runs the Flyway schema against the in-memory H2 database. */
@DataJpaTest
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
class UserRepositoryTest {

	@Autowired
	private UserRepository userRepository;

	@Test
	void savesAndFindsByUsername() {
		userRepository.saveAndFlush(user("player1"));

		assertThat(userRepository.findByUsername("player1")).get()
			.satisfies(u -> assertThat(u.getId()).isNotNull())
			.satisfies(u -> assertThat(u.getGame()).isNull());
		assertThat(userRepository.existsByUsername("player1")).isTrue();
		assertThat(userRepository.findByUsername("nobody")).isEmpty();
	}

	@Test
	void storesTheGame() {
		User user = user("player2");
		user.setGame("_".repeat(64));
		userRepository.saveAndFlush(user);

		assertThat(userRepository.findByUsername("player2")).get()
			.extracting(User::getGame)
			.isEqualTo("_".repeat(64));
	}

	@Test
	void usernamesAreUnique() {
		userRepository.saveAndFlush(user("player3"));

		assertThatThrownBy(() -> userRepository.saveAndFlush(user("player3")))
			.isInstanceOf(DataIntegrityViolationException.class);
	}

	static User user(String username) {
		User user = new User();
		user.setUsername(username);
		user.setPassword("{noop}secret");
		return user;
	}
}
