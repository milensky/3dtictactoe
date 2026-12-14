package tictactoe.game.web;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.hasSize;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestBuilders.formLogin;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.oidcLogin;
import static org.springframework.security.test.web.servlet.response.SecurityMockMvcResultMatchers.unauthenticated;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.oauth2.core.oidc.OidcIdToken;
import org.springframework.test.web.servlet.MockMvc;

import tictactoe.game.web.model.User;
import tictactoe.game.web.security.AppOidcUser;
import tictactoe.game.web.service.GoogleUserService;
import tictactoe.game.web.service.UserService;

/** The app with the Google client registered, as the "google" profile does. */
@SpringBootTest(properties = {
		"spring.security.oauth2.client.registration.google.client-id=test-client-id",
		"spring.security.oauth2.client.registration.google.client-secret=test-secret",
		"spring.security.oauth2.client.registration.google.scope=openid,profile,email" })
@AutoConfigureMockMvc
class GoogleLoginWebTest {

	@Autowired
	private MockMvc mvc;

	@Autowired
	private GoogleUserService googleUserService;

	@Autowired
	private UserService userService;

	@Test
	void loginPageOffersGoogleSignIn() throws Exception {
		mvc.perform(get("/login"))
			.andExpect(status().isOk())
			.andExpect(content().string(containsString("/oauth2/authorization/google")))
			.andExpect(content().string(containsString("Sign in with Google")));
	}

	@Test
	void googleSignInRedirectsToGoogle() throws Exception {
		mvc.perform(get("/oauth2/authorization/google"))
			.andExpect(status().is3xxRedirection())
			.andExpect(header().string("Location", containsString("https://accounts.google.com/o/oauth2/")))
			.andExpect(header().string("Location", containsString("client_id=test-client-id")))
			.andExpect(header().string("Location", containsString("scope=openid%20profile%20email")))
			.andExpect(header().string("Location", containsString("redirect_uri=http://localhost/login/oauth2/code/google")));
	}

	@Test
	void googleUserPlaysAndTheGameIsSavedUnderTheirAccount() throws Exception {
		String googleId = "google-" + UUID.randomUUID();
		User user = googleUserService.findOrCreate(googleId, "gamer" + googleId.substring(7, 13) + "@example.com",
				"Gamer");
		MockHttpSession session = new MockHttpSession();
		var login = oidcLogin().oidcUser(appUser(googleId, user.getUsername()));

		mvc.perform(get("/game").session(session).with(login))
			.andExpect(status().isOk())
			.andExpect(content().string(containsString(user.getUsername())));
		mvc.perform(post("/statusupdate").session(session).with(login).with(csrf()).param("clicked", "3:3:3"))
			.andExpect(status().isOk())
			.andExpect(jsonPath("$.human[0]").value("3:3:3"))
			.andExpect(jsonPath("$.computer", hasSize(1)));

		assertThat(userService.loadGame(user.getUsername())).get().asString().endsWith("X");
	}

	@Test
	void googleOnlyAccountsCannotUseThePasswordForm() throws Exception {
		User user = googleUserService.findOrCreate("google-" + UUID.randomUUID(), "nopassword@example.com", null);

		mvc.perform(formLogin("/login").user(user.getUsername()).password(""))
			.andExpect(unauthenticated());
		mvc.perform(formLogin("/login").user(user.getUsername()).password("null"))
			.andExpect(unauthenticated());
	}

	private static AppOidcUser appUser(String googleId, String username) {
		OidcIdToken idToken = new OidcIdToken("token", Instant.now(), Instant.now().plusSeconds(300),
				Map.of("sub", googleId));
		return new AppOidcUser(List.of(new SimpleGrantedAuthority("ROLE_USER")), idToken, null, username);
	}
}
