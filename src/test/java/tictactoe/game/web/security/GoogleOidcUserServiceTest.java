package tictactoe.game.web.security;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import java.time.Instant;
import java.util.List;
import java.util.Map;

import org.junit.jupiter.api.Test;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.oauth2.core.oidc.OidcIdToken;
import org.springframework.security.oauth2.core.oidc.user.DefaultOidcUser;
import org.springframework.security.oauth2.core.oidc.user.OidcUser;
import org.springframework.security.oauth2.core.oidc.user.OidcUserAuthority;

import tictactoe.game.web.model.User;
import tictactoe.game.web.service.GoogleUserService;

class GoogleOidcUserServiceTest {

	@Test
	void mapsTheGoogleUserToTheLocalUsername() {
		OidcIdToken idToken = new OidcIdToken("token", Instant.now(), Instant.now().plusSeconds(60),
				Map.of("sub", "google-42", "email", "player@example.com", "name", "A Player"));
		OidcUser googleUser = new DefaultOidcUser(List.of(new OidcUserAuthority(idToken)), idToken);
		User local = new User();
		local.setUsername("playerx");
		GoogleUserService users = mock(GoogleUserService.class);
		when(users.findOrCreate("google-42", "player@example.com", "A Player")).thenReturn(local);

		OidcUser appUser = new GoogleOidcUserService(users).toAppUser(googleUser);

		assertThat(appUser).isInstanceOf(AppOidcUser.class);
		assertThat(appUser.getName()).isEqualTo("playerx");
		assertThat(appUser.getSubject()).isEqualTo("google-42");
		assertThat(appUser.getAuthorities()).extracting(GrantedAuthority::getAuthority).contains("ROLE_USER");
	}
}
