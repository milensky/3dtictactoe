package tictactoe.game.ai;

import tictactoe.game.model.Cube;

/**
 * A minimax search strategy. The computer ({@code O}) maximises, the human ({@code X}) minimises.
 */
public interface MinMax {

	int minMax(Cube cube, int depth, int alpha, int beta, char player);
}
