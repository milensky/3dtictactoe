package tictactoe.game.web.model;

import java.util.List;

import tictactoe.game.Computer;
import tictactoe.game.Game;
import tictactoe.game.Human;
import tictactoe.game.model.Cube;
import tictactoe.game.model.Point3D;

/**
 * JSON view of a game for the browser: the cells each player holds (as {@code "x:y:z"}) and the
 * outcome ({@code IN_PROGRESS}, {@code HUMAN_WON}, {@code COMPUTER_WON} or {@code DRAW}).
 */
public record GameState(List<String> human, List<String> computer, Game.Outcome outcome) {

	public static GameState of(Game game) {
		Cube cube = game.getStatus();
		var marked = cube.getAllMarkedBoxes();
		return new GameState(keys(marked.get(Human.MARK)), keys(marked.get(Computer.MARK)), game.getOutcome());
	}

	private static List<String> keys(List<Point3D> points) {
		return points.stream().map(Point3D::toKey).toList();
	}
}
