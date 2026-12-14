package tictactoe.game.web.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatIllegalArgumentException;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jdbc.test.autoconfigure.AutoConfigureTestDatabase;
import org.springframework.context.annotation.Import;

import tictactoe.game.web.model.User;
import tictactoe.game.web.repository.UserRepository;

@DataJpaTest
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
@Import(GoogleUserService.class)
class GoogleUserServiceTest {

	@Autowired
	private GoogleUserService service;

	@Autowired
	private UserRepository userRepository;

	@BeforeEach
	void clean() {
		userRepository.deleteAll();
	}

	@Test
	void firstSignInCreatesAnAccountWithoutPassword() {
		User user = service.findOrCreate("google-1", "Milen.Savov@example.com", "Milen Savov");

		assertThat(user.getId()).isNotNull();
		assertThat(user.getUsername()).isEqualTo("milen.savov");
		assertThat(user.getGoogleId()).isEqualTo("google-1");
		assertThat(user.getEmail()).isEqualTo("Milen.Savov@example.com");
		assertThat(user.getPassword()).isNull();
	}

	@Test
	void laterSignInsReuseTheAccountAndRefreshTheEmail() {
		User first = service.findOrCreate("google-2", "old@example.com", "Someone");
		User again = service.findOrCreate("google-2", "new@example.com", "Someone");

		assertThat(again.getId()).isEqualTo(first.getId());
		assertThat(again.getUsername()).isEqualTo(first.getUsername());
		assertThat(userRepository.findByGoogleId("google-2")).get().extracting(User::getEmail)
			.isEqualTo("new@example.com");
		assertThat(userRepository.count()).isEqualTo(1);
	}

	@Test
	void neverTakesOverALocalAccountWithTheSameName() {
		User local = new User();
		local.setUsername("player1");
		local.setPassword("{noop}secret");
		userRepository.save(local);

		User google = service.findOrCreate("google-3", "player1@example.com", null);

		assertThat(google.getId()).isNotEqualTo(local.getId());
		assertThat(google.getUsername()).isEqualTo("player12");
	}

	@Test
	void usernamesAreDeduplicated() {
		assertThat(service.findOrCreate("a", "sameuser@example.com", null).getUsername()).isEqualTo("sameuser");
		assertThat(service.findOrCreate("b", "sameuser@gmail.com", null).getUsername()).isEqualTo("sameuser2");
		assertThat(service.findOrCreate("c", "sameuser@other.org", null).getUsername()).isEqualTo("sameuser3");
	}

	@Test
	void usernamesStayWithinTheAllowedLength() {
		String shortName = service.uniqueUsername("ab@example.com", null);
		String longName = service.uniqueUsername("a.very.long.email.address.for.testing.purposes@example.com", null);
		String fromDisplayName = service.uniqueUsername(null, "Иван Ivan Petrov!");
		String fallback = service.uniqueUsername(null, null);

		assertThat(shortName).startsWith("ab").hasSizeBetween(6, 32);
		assertThat(longName).hasSizeBetween(6, 28);
		assertThat(fromDisplayName).isEqualTo("ivanpetrov");
		assertThat(fallback).isEqualTo("player");
	}

	@Test
	void requiresAGoogleId() {
		assertThatIllegalArgumentException().isThrownBy(() -> service.findOrCreate(" ", "x@example.com", null));
	}
}
