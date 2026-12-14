package tictactoe.game;

import tictactoe.game.model.Point3D;

public interface Player {

	char EMPTY_MARK = '_';

	/**
	 * Makes a move.
	 *
	 * @param p the requested cell (ignored by players that choose their own move)
	 * @return the cell that was marked, or {@code null} if the move was not possible
	 */
	Point3D play(Point3D p);
}
