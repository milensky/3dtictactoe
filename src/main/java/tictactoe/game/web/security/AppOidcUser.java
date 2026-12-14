package tictactoe.game.web.security;

import java.util.Collection;

import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.oauth2.core.oidc.OidcIdToken;
import org.springframework.security.oauth2.core.oidc.OidcUserInfo;
import org.springframework.security.oauth2.core.oidc.user.DefaultOidcUser;

/**
 * A Google-authenticated user whose {@link #getName()} is the local username, so the rest of
 * the app (saved games, the page header) works the same as for username/password accounts.
 */
public class AppOidcUser extends DefaultOidcUser {

	private static final long serialVersionUID = 1L;

	private final String username;

	public AppOidcUser(Collection<? extends GrantedAuthority> authorities, OidcIdToken idToken,
			OidcUserInfo userInfo, String username) {
		super(authorities, idToken, userInfo, "sub");
		this.username = username;
	}

	@Override
	public String getName() {
		return username;
	}
}
