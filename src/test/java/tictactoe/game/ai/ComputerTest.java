package tictactoe.game.ai;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.stream.Stream;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.api.Test;

import tictactoe.game.Computer;
import tictactoe.game.Game;
import tictactoe.game.Human;
import tictactoe.game.model.Cube;
import tictactoe.game.model.Point3D;

class ComputerTest {

	static Stream<MinMax> strategies() {
		return Stream.of(new MinMaxAB(), new MinMaxWeak());
	}

	@ParameterizedTest
	@MethodSource("strategies")
	void completesItsOwnLine(MinMax strategy) {
		Cube cube = new Cube(Game.GAME_SIZE);
		mark(cube, Computer.MARK, "1:1:0", "1:1:1", "1:1:2");
		mark(cube, Human.MARK, "0:0:0", "3:0:0", "0:3:0");

		Point3D move = new Computer(cube, strategy).play(null);

		assertThat(move).isEqualTo(new Point3D(1, 1, 3));
		assertThat(cube.evaluate()).isEqualTo(Cube.COMPUTER_WINS);
	}

	@Test
	void hardComputerBlocksAnImmediateThreat() {
		Cube cube = new Cube(Game.GAME_SIZE);
		mark(cube, Human.MARK, "2:0:0", "2:1:0", "2:2:0");
		mark(cube, Computer.MARK, "0:0:3", "3:3:1");

		Point3D move = new Computer(cube, new MinMaxAB()).play(null);

		assertThat(move).isEqualTo(new Point3D(2, 3, 0));
	}

	@Test
	void returnsNullWhenTheCubeIsFull() {
		Cube cube = new Cube(Game.GAME_SIZE);
		cube.getAvailableMoves().forEach(p -> cube.setBoxStatus(p, Human.MARK));

		assertThat(new Computer(cube, new MinMaxWeak()).play(null)).isNull();
	}

	private static void mark(Cube cube, char mark, String... keys) {
		for (String key : keys) {
			cube.setBoxStatus(Point3D.parse(key), mark);
		}
	}
}
