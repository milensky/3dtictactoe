package tictactoe.game.web.service;

import java.util.Optional;

import tictactoe.game.web.model.User;

public interface UserService {

	/** Stores a new user, hashing the password. */
	void save(User user);

	Optional<User> findByUsername(String username);

	boolean exists(String username);

	/** Returns the user's saved game, if any. */
	Optional<String> loadGame(String username);

	/** Saves the user's current game. */
	void saveGame(String username, String game);
}
