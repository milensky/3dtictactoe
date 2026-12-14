package tictactoe.game.web.service;

import java.util.Locale;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import tictactoe.game.web.model.User;
import tictactoe.game.web.repository.UserRepository;

/**
 * Finds or creates the local account for a Google sign-in. Accounts are matched only by the
 * Google account id, never by email, so a Google sign-in can't take over an existing local
 * account.
 */
@Service
public class GoogleUserService {

	static final int MIN_USERNAME = 6;

	static final int MAX_USERNAME = 32;

	private final UserRepository userRepository;

	public GoogleUserService(UserRepository userRepository) {
		this.userRepository = userRepository;
	}

	@Transactional
	public User findOrCreate(String googleId, String email, String displayName) {
		if (googleId == null || googleId.isBlank()) {
			throw new IllegalArgumentException("Google account id is required");
		}
		return userRepository.findByGoogleId(googleId).map(user -> {
			user.setEmail(email);
			return user;
		}).orElseGet(() -> {
			User user = new User();
			user.setGoogleId(googleId);
			user.setEmail(email);
			user.setUsername(uniqueUsername(email, displayName));
			return userRepository.save(user);
		});
	}

	/**
	 * Derives a username from the email's local part (or the display name), keeping it within the
	 * 6-32 characters local accounts use and adding a number if it is taken.
	 */
	String uniqueUsername(String email, String displayName) {
		String base = sanitize((email != null && email.contains("@")) ? email.substring(0, email.indexOf('@'))
				: displayName);
		if (base.isEmpty()) {
			base = "player";
		}
		if (base.length() < MIN_USERNAME) {
			base = base + "_player".substring(0, MIN_USERNAME - base.length() + 1);
		}
		base = base.substring(0, Math.min(base.length(), MAX_USERNAME - 4));
		String candidate = base;
		for (int n = 2; userRepository.existsByUsername(candidate); n++) {
			candidate = base + n;
		}
		return candidate;
	}

	private static String sanitize(String text) {
		if (text == null) {
			return "";
		}
		return text.toLowerCase(Locale.ROOT).replaceAll("[^a-z0-9._-]", "");
	}
}
