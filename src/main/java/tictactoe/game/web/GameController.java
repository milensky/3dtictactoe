package tictactoe.game.web;

import java.security.Principal;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;

import tictactoe.game.Game;
import tictactoe.game.model.Cube;
import tictactoe.game.web.model.GameState;
import tictactoe.game.web.service.UserService;

@Controller
public class GameController {

	private static final Logger log = LoggerFactory.getLogger(GameController.class);

	private final UserService userService;

	/** Session-scoped proxy: one game per browser session. */
	private final Game game;

	public GameController(UserService userService, Game game) {
		this.userService = userService;
		this.game = game;
	}

	@GetMapping("/game")
	public String game() {
		return "game";
	}

	@PostMapping("/newgame")
	public String newGame(@RequestParam(value = "level", required = false) String level, Principal principal) {
		game.newGame(Game.Strategy.fromLevel(level));
		save(principal);
		return "redirect:/game";
	}

	/** Returns the current game, restoring the user's saved game at the start of a session. */
	@GetMapping("/loadgame")
	@ResponseBody
	public GameState loadGame(Principal principal) {
		if (game.isFresh()) {
			userService.loadGame(principal.getName()).ifPresent(this::restore);
		}
		return GameState.of(game);
	}

	/** Plays the human move {@code clicked} ("x:y:z") and the computer's reply. */
	@PostMapping("/statusupdate")
	@ResponseBody
	public GameState statusUpdate(@RequestParam(value = "clicked", required = false) String clicked,
			Principal principal) {
		if (clicked != null && !clicked.isBlank()) {
			game.play(clicked);
			save(principal);
		}
		return GameState.of(game);
	}

	@PostMapping("/undo")
	@ResponseBody
	public GameState undo(Principal principal) {
		game.undo();
		save(principal);
		return GameState.of(game);
	}

	@ExceptionHandler({ IllegalArgumentException.class, IllegalStateException.class })
	public ResponseEntity<String> badMove(RuntimeException e) {
		return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(e.getMessage());
	}

	private void restore(String marks) {
		try {
			game.restore(Cube.fromMarks(marks, Game.GAME_SIZE));
		}
		catch (IllegalArgumentException e) {
			log.warn("Ignoring unreadable saved game: {}", e.getMessage());
		}
	}

	private void save(Principal principal) {
		userService.saveGame(principal.getName(), game.getStatus().toMarks());
	}
}
