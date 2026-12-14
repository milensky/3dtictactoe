package tictactoe.game.web;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.hasSize;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.security.test.web.servlet.response.SecurityMockMvcResultMatchers.authenticated;
import static org.springframework.security.test.web.servlet.response.SecurityMockMvcResultMatchers.unauthenticated;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestBuilders.formLogin;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.model;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.view;

import java.util.UUID;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.test.web.servlet.MockMvc;

import tictactoe.game.web.model.User;
import tictactoe.game.web.service.UserService;

@SpringBootTest
@AutoConfigureMockMvc
class TicTacToeWebTest {

	private static final String PASSWORD = "password123";

	@Autowired
	private MockMvc mvc;

	@Autowired
	private UserService userService;

	private String username;

	@BeforeEach
	void createUser() {
		username = "user" + UUID.randomUUID().toString().substring(0, 8);
		User user = new User();
		user.setUsername(username);
		user.setPassword(PASSWORD);
		userService.save(user);
	}

	@Test
	void loginAndRegistrationPagesArePublic() throws Exception {
		mvc.perform(get("/login")).andExpect(status().isOk()).andExpect(view().name("login"))
			// Google sign-in only appears with the "google" profile.
			.andExpect(model().attribute("googleLogin", false));
		mvc.perform(get("/registration")).andExpect(status().isOk()).andExpect(view().name("registration"));
		mvc.perform(get("/resources/js/game.js")).andExpect(status().isOk());
		mvc.perform(get("/actuator/health")).andExpect(status().isOk()).andExpect(jsonPath("$.status").value("UP"));
	}

	@Test
	void gameRequiresLogin() throws Exception {
		mvc.perform(get("/game")).andExpect(status().is3xxRedirection()).andExpect(redirectedUrl("/login"));
		mvc.perform(get("/")).andExpect(status().is3xxRedirection()).andExpect(redirectedUrl("/login"));
	}

	@Test
	void formLoginWorksWithStoredPassword() throws Exception {
		mvc.perform(formLogin("/login").user(username).password(PASSWORD))
			.andExpect(authenticated().withUsername(username))
			.andExpect(redirectedUrl("/game"));
		mvc.perform(formLogin("/login").user(username).password("wrong-password"))
			.andExpect(unauthenticated())
			.andExpect(redirectedUrl("/login?error"));
	}

	@Test
	void registrationCreatesTheUserAndLogsIn() throws Exception {
		String newUser = "new" + UUID.randomUUID().toString().substring(0, 8);
		MockHttpSession session = new MockHttpSession();

		mvc.perform(post("/registration").session(session)
			.with(csrf())
			.param("username", newUser)
			.param("password", PASSWORD)
			.param("passwordConfirm", PASSWORD))
			.andExpect(redirectedUrl("/game"));

		assertThat(userService.exists(newUser)).isTrue();
		mvc.perform(get("/game").session(session)).andExpect(status().isOk()).andExpect(view().name("game"));
	}

	@Test
	void registrationValidatesInput() throws Exception {
		mvc.perform(post("/registration").with(csrf())
			.param("username", "short")
			.param("password", "1234")
			.param("passwordConfirm", "different"))
			.andExpect(status().isOk())
			.andExpect(view().name("registration"))
			.andExpect(model().attributeHasFieldErrors("userForm", "username", "password", "passwordConfirm"));

		mvc.perform(post("/registration").with(csrf())
			.param("username", username)
			.param("password", PASSWORD)
			.param("passwordConfirm", PASSWORD))
			.andExpect(model().attributeHasFieldErrorCode("userForm", "username", "Duplicate.userForm.username"));
	}

	@Test
	void playsAMoveAndSavesTheGame() throws Exception {
		MockHttpSession session = new MockHttpSession();

		mvc.perform(get("/loadgame").session(session).with(user(username)))
			.andExpect(status().isOk())
			.andExpect(jsonPath("$.human", hasSize(0)))
			.andExpect(jsonPath("$.outcome").value("IN_PROGRESS"));

		mvc.perform(post("/statusupdate").session(session).with(user(username)).with(csrf()).param("clicked", "0:0:0"))
			.andExpect(status().isOk())
			.andExpect(jsonPath("$.human[0]").value("0:0:0"))
			.andExpect(jsonPath("$.computer", hasSize(1)));

		assertThat(userService.loadGame(username)).get().asString().hasSize(64).startsWith("X");

		// A new session (e.g. after logging in again) picks the saved game up from the database.
		mvc.perform(get("/loadgame").session(new MockHttpSession()).with(user(username)))
			.andExpect(jsonPath("$.human[0]").value("0:0:0"))
			.andExpect(jsonPath("$.computer", hasSize(1)));
	}

	@Test
	void takenCellIsABadRequest() throws Exception {
		MockHttpSession session = new MockHttpSession();
		mvc.perform(post("/statusupdate").session(session).with(user(username)).with(csrf()).param("clicked", "1:1:1"))
			.andExpect(status().isOk());

		mvc.perform(post("/statusupdate").session(session).with(user(username)).with(csrf()).param("clicked", "1:1:1"))
			.andExpect(status().isBadRequest());
		mvc.perform(post("/statusupdate").session(session).with(user(username)).with(csrf()).param("clicked", "9:9:9"))
			.andExpect(status().isBadRequest());
	}

	@Test
	void movesNeedACsrfToken() throws Exception {
		mvc.perform(post("/statusupdate").with(user(username)).param("clicked", "0:0:0"))
			.andExpect(status().isForbidden());
	}

	@Test
	void undoAndNewGame() throws Exception {
		MockHttpSession session = new MockHttpSession();
		mvc.perform(post("/statusupdate").session(session).with(user(username)).with(csrf()).param("clicked", "2:2:2"));

		mvc.perform(post("/undo").session(session).with(user(username)).with(csrf()))
			.andExpect(jsonPath("$.human", hasSize(0)))
			.andExpect(jsonPath("$.computer", hasSize(0)));

		mvc.perform(post("/statusupdate").session(session).with(user(username)).with(csrf()).param("clicked", "2:2:2"));
		mvc.perform(post("/newgame").session(session).with(user(username)).with(csrf()).param("level", "easy"))
			.andExpect(redirectedUrl("/game"));
		mvc.perform(get("/loadgame").session(session).with(user(username)))
			.andExpect(jsonPath("$.human", hasSize(0)));
		assertThat(userService.loadGame(username)).get().isEqualTo("_".repeat(64));
	}

	@Test
	void gamePageRendersWithCsrfMetaTags() throws Exception {
		mvc.perform(get("/game").with(user(username)))
			.andExpect(status().isOk())
			.andExpect(result -> assertThat(result.getResponse().getContentAsString())
				.contains("name=\"_csrf\"")
				.contains(username));
	}
}
