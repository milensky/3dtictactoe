package tictactoe.game.web.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.context.annotation.SessionScope;

import tictactoe.game.Game;

@Configuration
public class GameConfig {

	/** Each logged-in browser session plays its own game. */
	@Bean
	@SessionScope
	Game game() {
		return new Game();
	}
}
