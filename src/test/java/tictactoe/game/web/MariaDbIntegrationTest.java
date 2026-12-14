package tictactoe.game.web;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.test.context.ActiveProfiles;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.mariadb.MariaDBContainer;

import tictactoe.game.web.model.User;
import tictactoe.game.web.service.UserService;

/**
 * Runs the app against a real MariaDB in Docker using the {@code mariadb} profile. Skipped when
 * Docker is not available.
 */
@SpringBootTest
@ActiveProfiles("mariadb")
@Testcontainers(disabledWithoutDocker = true)
class MariaDbIntegrationTest {

	@Container
	@ServiceConnection
	static MariaDBContainer mariaDb = new MariaDBContainer("mariadb:11.8");

	@Autowired
	private UserService userService;

	@Test
	void migratesSchemaAndStoresUsersAndGames() {
		User user = new User();
		user.setUsername("mariadb-player");
		user.setPassword("password123");
		userService.save(user);

		userService.saveGame("mariadb-player", "X" + "_".repeat(63));

		assertThat(userService.exists("mariadb-player")).isTrue();
		assertThat(userService.loadGame("mariadb-player")).contains("X" + "_".repeat(63));
	}
}
