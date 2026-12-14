package tictactoe.game.model;

/**
 * A cell coordinate inside the cube.
 */
public record Point3D(int x, int y, int z) {

	/**
	 * Parses coordinates in the {@code "x:y:z"} form used by the web client.
	 *
	 * @throws IllegalArgumentException if the text is not three colon-separated integers
	 */
	public static Point3D parse(String text) {
		if (text == null) {
			throw new IllegalArgumentException("Coordinates are required");
		}
		String[] parts = text.split(":");
		if (parts.length != 3) {
			throw new IllegalArgumentException("Invalid coordinates: " + text);
		}
		try {
			return new Point3D(Integer.parseInt(parts[0].trim()), Integer.parseInt(parts[1].trim()),
					Integer.parseInt(parts[2].trim()));
		}
		catch (NumberFormatException e) {
			throw new IllegalArgumentException("Invalid coordinates: " + text, e);
		}
	}

	/** Coordinates in the {@code "x:y:z"} form used by the web client. */
	public String toKey() {
		return x + ":" + y + ":" + z;
	}

	@Override
	public String toString() {
		return "[" + x + ", " + y + ", " + z + "]";
	}
}
