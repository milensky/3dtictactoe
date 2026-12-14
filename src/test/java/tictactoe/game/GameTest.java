package tictactoe.game;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatIllegalArgumentException;
import static org.assertj.core.api.Assertions.assertThatIllegalStateException;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import tictactoe.game.model.Cube;
import tictactoe.game.model.Point3D;

class GameTest {

	@Test
	void humanMoveIsAnsweredByTheComputer() {
		Game game = new Game();

		Cube cube = game.play("0:0:0");

		assertThat(cube.getMark(new Point3D(0, 0, 0))).isEqualTo(Human.MARK);
		assertThat(cube.getAllMarkedBoxes().get(Computer.MARK)).hasSize(1);
		assertThat(game.getOutcome()).isEqualTo(Game.Outcome.IN_PROGRESS);
	}

	@Test
	void takenCellIsRejectedWithoutGivingTheComputerAFreeMove() {
		Game game = new Game();
		game.play("0:0:0");
		String before = game.getStatus().toMarks();

		assertThatIllegalArgumentException().isThrownBy(() -> game.play("0:0:0"));
		assertThat(game.getStatus().toMarks()).isEqualTo(before);
	}

	@ParameterizedTest
	@CsvSource(delimiter = '|', value = { "''", "1:2", "a:b:c", "4:0:0", "0:0:-1" })
	void invalidCoordinatesAreRejected(String move) {
		Game game = new Game();
		assertThatIllegalArgumentException().isThrownBy(() -> game.play(move));
		assertThat(game.isFresh()).isTrue();
	}

	@Test
	void undoTakesBackBothMoves() {
		Game game = new Game();
		game.play("0:0:0");
		game.play("1:1:1");

		game.undo();

		Cube cube = game.getStatus();
		assertThat(cube.getAllMarkedBoxes().get(Human.MARK)).containsExactly(new Point3D(0, 0, 0));
		assertThat(cube.getAllMarkedBoxes().get(Computer.MARK)).hasSize(1);
	}

	@Test
	void undoOnAFreshGameDoesNothing() {
		Game game = new Game();
		game.undo();
		assertThat(game.isFresh()).isTrue();
	}

	@Test
	void winningMoveEndsTheGameWithoutAComputerReply() {
		Game game = new Game(cubeWithHumanMarks("0:0:0", "0:0:1", "0:0:2"), Game.Strategy.WEAK);
		int computerMarksBefore = game.getStatus().getAllMarkedBoxes().get(Computer.MARK).size();

		game.play("0:0:3");

		assertThat(game.getOutcome()).isEqualTo(Game.Outcome.HUMAN_WON);
		assertThat(game.getStatus().getAllMarkedBoxes().get(Computer.MARK)).hasSize(computerMarksBefore);
		assertThatIllegalStateException().isThrownBy(() -> game.play("3:3:3"));
	}

	@Test
	void undoAfterAWinningMoveRemovesOnlyThatMove() {
		Game game = new Game(cubeWithHumanMarks("0:0:0", "0:0:1", "0:0:2"), Game.Strategy.WEAK);
		game.play("0:0:3");

		game.undo();

		assertThat(game.getOutcome()).isEqualTo(Game.Outcome.IN_PROGRESS);
		assertThat(game.getStatus().isFree(new Point3D(0, 0, 3))).isTrue();
		assertThat(game.getStatus().getAllMarkedBoxes().get(Human.MARK)).hasSize(3);
	}

	@Test
	void fullBoardWithoutALineIsADraw() {
		// A full 4x4x4 board in which neither player has any of the 76 lines.
		String marks = "XXOXOXOOXXOXXOXOOOXOXOXXOXOXXOOXOXXOOXOXOOXOXXOOOOXXXOOXOOXOOXOO";
		Game game = new Game(Cube.fromMarks(marks, Game.GAME_SIZE), Game.Strategy.FULL);

		assertThat(game.getOutcome()).isEqualTo(Game.Outcome.DRAW);
		assertThatIllegalStateException().isThrownBy(() -> game.play("0:0:0"));
	}

	@Test
	void newGameClearsTheBoardAndSwitchesStrategy() {
		Game game = new Game();
		game.play("0:0:0");

		game.newGame(Game.Strategy.WEAK);

		assertThat(game.isFresh()).isTrue();
		assertThat(game.getStrategy()).isEqualTo(Game.Strategy.WEAK);
	}

	@Test
	void restoreLoadsASavedPosition() {
		Game game = new Game();
		Cube saved = cubeWithHumanMarks("1:2:3");

		game.restore(saved);

		assertThat(game.getStatus().toMarks()).isEqualTo(saved.toMarks());
		assertThat(game.isFresh()).isFalse();
	}

	@ParameterizedTest
	@CsvSource({ "easy,WEAK", "EASY,WEAK", "hard,FULL", "anything,FULL" })
	void levelMapsToStrategy(String level, Game.Strategy expected) {
		assertThat(Game.Strategy.fromLevel(level)).isEqualTo(expected);
	}

	@Test
	void missingLevelMeansHard() {
		assertThat(Game.Strategy.fromLevel(null)).isEqualTo(Game.Strategy.FULL);
	}

	static Cube cubeWithHumanMarks(String... keys) {
		Cube cube = new Cube(Game.GAME_SIZE);
		for (String key : keys) {
			cube.setBoxStatus(Point3D.parse(key), Human.MARK);
		}
		return cube;
	}
}
