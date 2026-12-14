package tictactoe.game.ai;

import java.util.List;

import tictactoe.game.Computer;
import tictactoe.game.Human;
import tictactoe.game.model.Cube;
import tictactoe.game.model.Point3D;

/**
 * Plain alpha-beta minimax without move-ordering or depth bonuses. It misses some threats and can
 * be beaten ("easy" level).
 */
public class MinMaxWeak implements MinMax {

	@Override
	public int minMax(Cube cube, int depth, int alpha, int beta, char player) {
		List<Point3D> nextMoves = cube.getAvailableMoves();
		if (nextMoves.isEmpty() || depth == 0) {
			return cube.evaluate();
		}
		for (Point3D move : nextMoves) {
			cube.setBoxStatus(move, player);
			if (player == Computer.MARK) {
				int score = minMax(cube, depth - 1, alpha, beta, Human.MARK);
				if (score > alpha) {
					alpha = score;
				}
			}
			else {
				int score = minMax(cube, depth - 1, alpha, beta, Computer.MARK);
				if (score < beta) {
					beta = score;
				}
			}
			cube.setFree(move);
			if (alpha >= beta) {
				break;
			}
		}
		return (player == Computer.MARK) ? alpha : beta;
	}
}
