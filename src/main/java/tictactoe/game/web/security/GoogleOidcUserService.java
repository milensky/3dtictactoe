package tictactoe.game.web.security;

import java.util.HashSet;
import java.util.Set;

import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.oauth2.client.oidc.userinfo.OidcUserRequest;
import org.springframework.security.oauth2.client.oidc.userinfo.OidcUserService;
import org.springframework.security.oauth2.core.OAuth2AuthenticationException;
import org.springframework.security.oauth2.core.oidc.user.OidcUser;

import tictactoe.game.web.model.User;
import tictactoe.game.web.service.GoogleUserService;

/** Loads the Google user and maps it to a local account, creating one on first sign-in. */
public class GoogleOidcUserService extends OidcUserService {

	private final GoogleUserService googleUserService;

	public GoogleOidcUserService(GoogleUserService googleUserService) {
		this.googleUserService = googleUserService;
	}

	@Override
	public OidcUser loadUser(OidcUserRequest request) throws OAuth2AuthenticationException {
		return toAppUser(super.loadUser(request));
	}

	/** Maps an authenticated Google user to the local account. */
	OidcUser toAppUser(OidcUser googleUser) {
		User user = googleUserService.findOrCreate(googleUser.getSubject(), googleUser.getEmail(),
				googleUser.getFullName());
		Set<GrantedAuthority> authorities = new HashSet<>(googleUser.getAuthorities());
		authorities.add(new SimpleGrantedAuthority("ROLE_USER"));
		return new AppOidcUser(authorities, googleUser.getIdToken(), googleUser.getUserInfo(), user.getUsername());
	}
}
