package tictactoe.game.model;

/**
 * A single cell of the cube holding a player's mark or {@link tictactoe.game.Player#EMPTY_MARK}.
 */
public class Box {

	private char mark;

	public Box(char mark) {
		this.mark = mark;
	}

	public void setMark(char mark) {
		this.mark = mark;
	}

	public char getMark() {
		return mark;
	}
}
