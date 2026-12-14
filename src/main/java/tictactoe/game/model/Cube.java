package tictactoe.game.model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;

import tictactoe.game.Computer;
import tictactoe.game.Human;
import tictactoe.game.Player;

/**
 * The game board: an N x N x N cube of {@link Box}es addressed as {@code cube[x][y][z]}.
 */
public class Cube {

	/** Score of a cube in which the human has a complete line. */
	public static final int HUMAN_WINS = -1000;

	/** Score of a cube in which the computer has a complete line. */
	public static final int COMPUTER_WINS = 1000;

	private final int size;

	private final Box[][][] cube;

	/** Every straight line of {@code size} cells: rows, columns, pillars, face and space diagonals. */
	private final List<Point3D[]> lines;

	public Cube(int size) {
		this.size = size;
		this.cube = new Box[size][size][size];
		for (int x = 0; x < size; x++) {
			for (int y = 0; y < size; y++) {
				for (int z = 0; z < size; z++) {
					cube[x][y][z] = new Box(Player.EMPTY_MARK);
				}
			}
		}
		this.lines = computeLines(size);
	}

	/**
	 * Wraps an existing box array. The array must be a cube (equal length in every dimension).
	 */
	public Cube(Box[][][] cube) {
		this.size = cube.length;
		for (Box[][] plane : cube) {
			if (plane.length != size) {
				throw new IllegalArgumentException("Box array is not a cube");
			}
			for (Box[] row : plane) {
				if (row.length != size) {
					throw new IllegalArgumentException("Box array is not a cube");
				}
			}
		}
		this.cube = cube;
		this.lines = computeLines(size);
	}

	/**
	 * Restores a cube from the compact form produced by {@link #toMarks()}.
	 */
	public static Cube fromMarks(String marks, int size) {
		int cells = size * size * size;
		if (marks == null || marks.length() != cells) {
			throw new IllegalArgumentException("Expected " + cells + " marks");
		}
		Cube result = new Cube(size);
		int i = 0;
		for (int x = 0; x < size; x++) {
			for (int y = 0; y < size; y++) {
				for (int z = 0; z < size; z++) {
					char mark = marks.charAt(i++);
					if (mark != Player.EMPTY_MARK && mark != Human.MARK && mark != Computer.MARK) {
						throw new IllegalArgumentException("Unknown mark '" + mark + "'");
					}
					result.cube[x][y][z].setMark(mark);
				}
			}
		}
		return result;
	}

	/**
	 * Compact text form of the cube: one mark per cell in x, y, z order. Used to persist games.
	 */
	public String toMarks() {
		StringBuilder marks = new StringBuilder(size * size * size);
		for (int x = 0; x < size; x++) {
			for (int y = 0; y < size; y++) {
				for (int z = 0; z < size; z++) {
					marks.append(cube[x][y][z].getMark());
				}
			}
		}
		return marks.toString();
	}

	public int getSize() {
		return size;
	}

	public Box[][][] getCube() {
		return cube;
	}

	/** Returns true if the point lies inside the cube. */
	public boolean contains(Point3D p) {
		return p != null && inRange(p.x()) && inRange(p.y()) && inRange(p.z());
	}

	/** Marks a box. Points outside the cube are ignored. */
	public void setBoxStatus(Point3D coords, char mark) {
		if (contains(coords)) {
			box(coords).setMark(mark);
		}
	}

	/** Returns true if the box is empty. */
	public boolean isFree(Point3D point) {
		return box(point).getMark() == Player.EMPTY_MARK;
	}

	/** Returns the mark of the box. */
	public char getMark(Point3D point) {
		return box(point).getMark();
	}

	/** Empties the box. */
	public void setFree(Point3D point) {
		box(point).setMark(Player.EMPTY_MARK);
	}

	/** Empties every box. */
	public void clean() {
		forEachPoint(p -> setFree(p));
	}

	/** Copies all marks from another cube of the same size. */
	public void copyFrom(Cube other) {
		if (other.size != size) {
			throw new IllegalArgumentException("Cube sizes differ");
		}
		forEachPoint(p -> box(p).setMark(other.getMark(p)));
	}

	/** Returns true if there are any free boxes left. */
	public boolean hasMoreMoves() {
		for (Box[][] plane : cube) {
			for (Box[] row : plane) {
				for (Box box : row) {
					if (box.getMark() == Player.EMPTY_MARK) {
						return true;
					}
				}
			}
		}
		return false;
	}

	/** Returns true if no box has been marked yet. */
	public boolean isEmpty() {
		return getAvailableMoves().size() == size * size * size;
	}

	/** Returns the marked boxes of each player, keyed by the player's mark. */
	public Map<Character, List<Point3D>> getAllMarkedBoxes() {
		List<Point3D> humans = new ArrayList<>();
		List<Point3D> computers = new ArrayList<>();
		forEachPoint(p -> {
			char mark = getMark(p);
			if (mark == Human.MARK) {
				humans.add(p);
			}
			else if (mark == Computer.MARK) {
				computers.add(p);
			}
		});
		return Map.of(Human.MARK, humans, Computer.MARK, computers);
	}

	/** Returns all free boxes. */
	public List<Point3D> getAvailableMoves() {
		List<Point3D> moves = new ArrayList<>();
		forEachPoint(p -> {
			if (isFree(p)) {
				moves.add(p);
			}
		});
		return moves;
	}

	/**
	 * Scores the cube: {@link #HUMAN_WINS} if the human has a complete line, otherwise
	 * {@link #COMPUTER_WINS} if the computer has one, otherwise 0. The human is checked first.
	 */
	public int evaluate() {
		if (hasCompleteLine(Human.MARK)) {
			return HUMAN_WINS;
		}
		if (hasCompleteLine(Computer.MARK)) {
			return COMPUTER_WINS;
		}
		return 0;
	}

	/** Number of distinct winning lines in this cube (76 for the 4x4x4 game). */
	public int lineCount() {
		return lines.size();
	}

	/** All winning lines; exposed for tests. */
	List<Point3D[]> lines() {
		return Collections.unmodifiableList(lines);
	}

	private boolean hasCompleteLine(char mark) {
		for (Point3D[] line : lines) {
			boolean complete = true;
			for (Point3D p : line) {
				if (getMark(p) != mark) {
					complete = false;
					break;
				}
			}
			if (complete) {
				return true;
			}
		}
		return false;
	}

	private static List<Point3D[]> computeLines(int size) {
		List<Point3D[]> result = new ArrayList<>();
		for (int dx = -1; dx <= 1; dx++) {
			for (int dy = -1; dy <= 1; dy++) {
				for (int dz = -1; dz <= 1; dz++) {
					if (!isCanonicalDirection(dx, dy, dz)) {
						continue;
					}
					for (int sx : starts(dx, size)) {
						for (int sy : starts(dy, size)) {
							for (int sz : starts(dz, size)) {
								Point3D[] line = new Point3D[size];
								for (int i = 0; i < size; i++) {
									line[i] = new Point3D(sx + i * dx, sy + i * dy, sz + i * dz);
								}
								result.add(line);
							}
						}
					}
				}
			}
		}
		return result;
	}

	/** One direction per line: non-zero, with its first non-zero component positive. */
	private static boolean isCanonicalDirection(int dx, int dy, int dz) {
		if (dx != 0) {
			return dx > 0;
		}
		if (dy != 0) {
			return dy > 0;
		}
		return dz > 0;
	}

	private static int[] starts(int direction, int size) {
		if (direction == 1) {
			return new int[] { 0 };
		}
		if (direction == -1) {
			return new int[] { size - 1 };
		}
		int[] all = new int[size];
		for (int i = 0; i < size; i++) {
			all[i] = i;
		}
		return all;
	}

	private void forEachPoint(java.util.function.Consumer<Point3D> action) {
		for (int x = 0; x < size; x++) {
			for (int y = 0; y < size; y++) {
				for (int z = 0; z < size; z++) {
					action.accept(new Point3D(x, y, z));
				}
			}
		}
	}

	private boolean inRange(int value) {
		return value >= 0 && value < size;
	}

	private Box box(Point3D p) {
		return cube[p.x()][p.y()][p.z()];
	}

	@Override
	public String toString() {
		StringBuilder buff = new StringBuilder();
		for (int x = 0; x < size; x++) {
			buff.append("X=").append(x).append('\n');
			for (int y = 0; y < size; y++) {
				buff.append("  Y=").append(y).append("  ");
				for (int z = 0; z < size; z++) {
					buff.append(cube[x][y][z].getMark()).append(' ');
				}
				buff.append('\n');
			}
		}
		return buff.toString();
	}
}
