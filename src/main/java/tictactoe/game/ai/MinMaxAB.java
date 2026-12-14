package tictactoe.game.ai;

import java.util.List;

import tictactoe.game.Computer;
import tictactoe.game.Human;
import tictactoe.game.model.Cube;
import tictactoe.game.model.Point3D;

/**
 * Alpha-beta minimax that also rewards quicker wins and slower losses (the depth adjustment),
 * so it plays the strongest game ("hard" level).
 */
public class MinMaxAB implements MinMax {

	@Override
	public int minMax(Cube cube, int depth, int a, int b, char player) {
		int currentScore = cube.evaluate();
		List<Point3D> availableMoves = cube.getAvailableMoves();
		if (availableMoves.isEmpty() || depth == 0) {
			return currentScore;
		}
		if (player == Human.MARK) {
			for (Point3D toTest : availableMoves) {
				cube.setBoxStatus(toTest, Human.MARK);
				currentScore = minMax(cube, depth - 1, a, b, Computer.MARK);
				cube.setFree(toTest);
				if (currentScore < b) {
					b = currentScore;
				}
				b = b - depth;
				if (a >= b) {
					break;
				}
			}
			return b;
		}
		for (Point3D toTest : availableMoves) {
			cube.setBoxStatus(toTest, Computer.MARK);
			currentScore = minMax(cube, depth - 1, a, b, Human.MARK);
			cube.setFree(toTest);
			if (currentScore > a) {
				a = currentScore;
			}
			a = a + depth;
			if (a >= b) {
				break;
			}
		}
		return a;
	}
}
