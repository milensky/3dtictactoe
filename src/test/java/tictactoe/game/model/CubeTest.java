package tictactoe.game.model;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatIllegalArgumentException;

import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Stream;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

import tictactoe.game.Computer;
import tictactoe.game.Human;
import tictactoe.game.Player;

class CubeTest {

	private Cube cube;

	@BeforeEach
	void setUp() {
		cube = new Cube(4);
	}

	@Test
	void newCubeIsEmptyAndScoresZero() {
		assertThat(cube.isEmpty()).isTrue();
		assertThat(cube.getAvailableMoves()).hasSize(64);
		assertThat(cube.hasMoreMoves()).isTrue();
		assertThat(cube.evaluate()).isZero();
	}

	@Test
	@DisplayName("a 4x4x4 cube has 76 distinct winning lines (48 straight, 24 face diagonals, 4 space diagonals)")
	void has76DistinctLines() {
		assertThat(cube.lineCount()).isEqualTo(76);
		Set<Set<Point3D>> distinct = new HashSet<>();
		for (Point3D[] line : cube.lines()) {
			assertThat(line).hasSize(4).allMatch(cube::contains);
			distinct.add(Set.of(line));
		}
		assertThat(distinct).hasSize(76);
	}

	@Test
	void a3x3x3CubeHas49Lines() {
		assertThat(new Cube(3).lineCount()).isEqualTo(49);
	}

	static Stream<Arguments> everyLine() {
		return new Cube(4).lines().stream().map(line -> Arguments.of((Object) line));
	}

	@ParameterizedTest
	@MethodSource("everyLine")
	void humanWinsWithAnyCompleteLine(Point3D[] line) {
		for (Point3D p : line) {
			cube.setBoxStatus(p, Human.MARK);
		}
		assertThat(cube.evaluate()).isEqualTo(Cube.HUMAN_WINS);
	}

	@ParameterizedTest
	@MethodSource("everyLine")
	void computerWinsWithAnyCompleteLine(Point3D[] line) {
		for (Point3D p : line) {
			cube.setBoxStatus(p, Computer.MARK);
		}
		assertThat(cube.evaluate()).isEqualTo(Cube.COMPUTER_WINS);
	}

	@ParameterizedTest
	@MethodSource("everyLine")
	void threeInALineIsNotAWin(Point3D[] line) {
		for (int i = 0; i < 3; i++) {
			cube.setBoxStatus(line[i], Human.MARK);
		}
		cube.setBoxStatus(line[3], Computer.MARK);
		assertThat(cube.evaluate()).isZero();
	}

	@Test
	void verticalLineInBoxArrayIsAWin() {
		Box e = new Box(Player.EMPTY_MARK);
		Box x = new Box(Human.MARK);
		Box[][][] boxes = {
				{ { x, e, e, e }, { x, e, e, e }, { x, e, e, e }, { x, e, e, e } },
				{ { e, e, e, e }, { e, e, e, e }, { e, e, e, e }, { e, e, e, e } },
				{ { e, e, e, e }, { e, e, e, e }, { e, e, e, e }, { e, e, e, e } },
				{ { e, e, e, e }, { e, e, e, e }, { e, e, e, e }, { e, e, e, e } } };
		assertThat(new Cube(boxes).evaluate()).isEqualTo(Cube.HUMAN_WINS);
	}

	@Test
	void humanLineTakesPrecedenceWhenBothHaveALine() {
		for (int i = 0; i < 4; i++) {
			cube.setBoxStatus(new Point3D(0, 0, i), Human.MARK);
			cube.setBoxStatus(new Point3D(1, 1, i), Computer.MARK);
		}
		assertThat(cube.evaluate()).isEqualTo(Cube.HUMAN_WINS);
	}

	@Test
	void marksRoundTrip() {
		cube.setBoxStatus(new Point3D(0, 1, 2), Human.MARK);
		cube.setBoxStatus(new Point3D(3, 3, 3), Computer.MARK);

		String marks = cube.toMarks();
		Cube restored = Cube.fromMarks(marks, 4);

		assertThat(marks).hasSize(64);
		assertThat(restored.toMarks()).isEqualTo(marks);
		assertThat(restored.getMark(new Point3D(0, 1, 2))).isEqualTo(Human.MARK);
		assertThat(restored.getMark(new Point3D(3, 3, 3))).isEqualTo(Computer.MARK);
	}

	@Test
	void fromMarksRejectsBadInput() {
		assertThatIllegalArgumentException().isThrownBy(() -> Cube.fromMarks(null, 4));
		assertThatIllegalArgumentException().isThrownBy(() -> Cube.fromMarks("_".repeat(63), 4));
		assertThatIllegalArgumentException().isThrownBy(() -> Cube.fromMarks("?" + "_".repeat(63), 4));
	}

	@Test
	void pointsOutsideTheCubeAreIgnored() {
		cube.setBoxStatus(new Point3D(4, 0, 0), Human.MARK);
		cube.setBoxStatus(new Point3D(0, -1, 0), Human.MARK);
		assertThat(cube.isEmpty()).isTrue();
		assertThat(cube.contains(new Point3D(0, 4, 0))).isFalse();
		assertThat(cube.contains(null)).isFalse();
	}

	@Test
	void cleanEmptiesEveryBox() {
		cube.setBoxStatus(new Point3D(1, 2, 3), Human.MARK);
		cube.clean();
		assertThat(cube.isEmpty()).isTrue();
	}

	@Test
	void markedBoxesAreGroupedByPlayer() {
		cube.setBoxStatus(new Point3D(0, 0, 0), Human.MARK);
		cube.setBoxStatus(new Point3D(1, 1, 1), Computer.MARK);
		cube.setBoxStatus(new Point3D(2, 2, 2), Computer.MARK);

		var marked = cube.getAllMarkedBoxes();

		assertThat(marked.get(Human.MARK)).containsExactly(new Point3D(0, 0, 0));
		assertThat(marked.get(Computer.MARK)).containsExactly(new Point3D(1, 1, 1), new Point3D(2, 2, 2));
	}

	@Test
	void fullCubeHasNoMoreMoves() {
		List<Point3D> all = cube.getAvailableMoves();
		all.forEach(p -> cube.setBoxStatus(p, Computer.MARK));
		assertThat(cube.hasMoreMoves()).isFalse();
		assertThat(cube.getAvailableMoves()).isEmpty();
	}

	@Test
	void parsesClientCoordinates() {
		assertThat(Point3D.parse("1:2:3")).isEqualTo(new Point3D(1, 2, 3));
		assertThat(new Point3D(1, 2, 3).toKey()).isEqualTo("1:2:3");
		assertThatIllegalArgumentException().isThrownBy(() -> Point3D.parse("1:2"));
		assertThatIllegalArgumentException().isThrownBy(() -> Point3D.parse("a:b:c"));
		assertThatIllegalArgumentException().isThrownBy(() -> Point3D.parse(null));
	}
}
