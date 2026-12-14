package tictactoe.game;

import tictactoe.game.model.Cube;
import tictactoe.game.model.Point3D;

public class Human implements Player {

	public static final char MARK = 'X';

	private final Cube cube;

	public Human(Cube cube) {
		this.cube = cube;
	}

	@Override
	public Point3D play(Point3D p) {
		if (!cube.contains(p) || !cube.isFree(p)) {
			return null;
		}
		cube.setBoxStatus(p, MARK);
		return p;
	}
}
