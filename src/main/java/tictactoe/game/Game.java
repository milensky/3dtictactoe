package tictactoe.game;

import java.util.ArrayDeque;
import java.util.Deque;

import tictactoe.game.ai.MinMax;
import tictactoe.game.ai.MinMaxAB;
import tictactoe.game.ai.MinMaxWeak;
import tictactoe.game.model.Cube;
import tictactoe.game.model.Point3D;

/**
 * One game between a human and the computer. Not thread-safe: the web layer keeps one instance
 * per HTTP session.
 */
public class Game {

	public static final int GAME_SIZE = 4;

	/** Computer strength. */
	public enum Strategy {

		/** Beatable ("easy"). */
		WEAK,
		/** Strongest available ("hard"). */
		FULL;

		public static Strategy fromLevel(String level) {
			return "easy".equalsIgnoreCase(level) ? WEAK : FULL;
		}

		MinMax newMinMax() {
			return (this == WEAK) ? new MinMaxWeak() : new MinMaxAB();
		}
	}

	/** Result of the game so far. */
	public enum Outcome {

		IN_PROGRESS, HUMAN_WON, COMPUTER_WON, DRAW;

		public boolean isOver() {
			return this != IN_PROGRESS;
		}
	}

	private final Cube cube;

	private final Player human;

	private final Deque<Point3D> history = new ArrayDeque<>();

	private Strategy strategy;

	private Player computer;

	public Game() {
		this(new Cube(GAME_SIZE), Strategy.FULL);
	}

	public Game(Cube cube, Strategy strategy) {
		this.cube = cube;
		this.human = new Human(cube);
		setStrategy(strategy);
	}

	private void setStrategy(Strategy strategy) {
		this.strategy = strategy;
		this.computer = new Computer(cube, strategy.newMinMax());
	}

	/**
	 * Plays a human move and, unless that ends the game, the computer's reply.
	 *
	 * @param data the human move as {@code "x:y:z"}
	 * @return the cube after both moves
	 * @throws IllegalArgumentException if the coordinates are invalid or the cell is taken
	 * @throws IllegalStateException if the game is already over
	 */
	public Cube play(String data) {
		return play(Point3D.parse(data));
	}

	/** See {@link #play(String)}. */
	public Cube play(Point3D move) {
		if (getOutcome().isOver()) {
			throw new IllegalStateException("The game is over");
		}
		if (human.play(move) == null) {
			throw new IllegalArgumentException("Cell " + move + " is not available");
		}
		history.push(move);
		if (!getOutcome().isOver()) {
			Point3D reply = computer.play(null);
			if (reply != null) {
				history.push(reply);
			}
		}
		return cube;
	}

	public Cube getStatus() {
		return cube;
	}

	public Strategy getStrategy() {
		return strategy;
	}

	public Outcome getOutcome() {
		int score = cube.evaluate();
		if (score == Cube.HUMAN_WINS) {
			return Outcome.HUMAN_WON;
		}
		if (score == Cube.COMPUTER_WINS) {
			return Outcome.COMPUTER_WON;
		}
		return cube.hasMoreMoves() ? Outcome.IN_PROGRESS : Outcome.DRAW;
	}

	/** Clears the board and starts over against the given strategy. */
	public Cube newGame(Strategy strategy) {
		history.clear();
		cube.clean();
		setStrategy(strategy);
		return cube;
	}

	/**
	 * Replaces the board with a saved position. Undo history is not saved, so it starts empty.
	 */
	public Cube restore(Cube saved) {
		history.clear();
		cube.copyFrom(saved);
		return cube;
	}

	/** Returns true if no moves have been made in this game instance. */
	public boolean isFresh() {
		return history.isEmpty() && cube.isEmpty();
	}

	/**
	 * Takes back the human's last move together with the computer's reply to it, if there was one.
	 */
	public Cube undo() {
		while (!history.isEmpty()) {
			Point3D last = history.pop();
			char mark = cube.getMark(last);
			cube.setFree(last);
			if (mark == Human.MARK) {
				break;
			}
		}
		return cube;
	}
}
