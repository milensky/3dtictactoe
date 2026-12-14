package tictactoe.game;

import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import tictactoe.game.ai.MinMax;
import tictactoe.game.model.Cube;
import tictactoe.game.model.Point3D;

public class Computer implements Player {

	public static final char MARK = 'O';

	/** How many plies the computer looks ahead after its candidate move. */
	static final int SEARCH_DEPTH = 2;

	private static final Logger log = LoggerFactory.getLogger(Computer.class);

	private final Cube cube;

	private final MinMax minMaxStrategy;

	/**
	 * @param minMaxStrategy {@link tictactoe.game.ai.MinMaxWeak} makes mistakes and can be beaten;
	 * {@link tictactoe.game.ai.MinMaxAB} plays its best game
	 */
	public Computer(Cube cube, MinMax minMaxStrategy) {
		this.cube = cube;
		this.minMaxStrategy = minMaxStrategy;
	}

	/**
	 * Picks and marks the best move. The argument is ignored.
	 *
	 * @return the marked cell, or {@code null} if the cube is full
	 */
	@Override
	public Point3D play(Point3D ignored) {
		Point3D move = getNextMove();
		if (move != null) {
			cube.setBoxStatus(move, MARK);
		}
		return move;
	}

	private Point3D getNextMove() {
		Point3D bestMove = null;
		int bestScore = Integer.MIN_VALUE;
		List<Point3D> availableMoves = cube.getAvailableMoves();
		for (Point3D candidate : availableMoves) {
			cube.setBoxStatus(candidate, MARK);
			int score = minMaxStrategy.minMax(cube, SEARCH_DEPTH, Integer.MIN_VALUE, Integer.MAX_VALUE, Human.MARK);
			cube.setFree(candidate);
			log.trace("{} scored {}", candidate, score);
			if (bestMove == null || score > bestScore) {
				bestMove = candidate;
				bestScore = score;
			}
		}
		log.debug("Picked move {} with score {}", bestMove, bestScore);
		return bestMove;
	}
}
