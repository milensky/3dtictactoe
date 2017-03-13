package tictactoe.game;

import tictactoe.game.model.Cube;
import tictactoe.game.model.Point3D;

public class Human implements Player {

	public static final char MARK = 'X'; 
	private Cube cube;
	
	public Human (Cube cube) {
		this.cube = cube;
	}
	
	@Override
	public boolean play(Point3D p) {
		if (cube.isFree(p) == true) {
			cube.setBoxStatus(p, Human.MARK);
			return true;
		}
		else {
			System.out.println("try again");
			return false;
		}
	}
	
	

}
