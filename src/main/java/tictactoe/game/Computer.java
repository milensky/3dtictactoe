package tictactoe.game;

import java.util.List;

import tictactoe.game.model.Cube;
import tictactoe.game.model.Point3D;


public class Computer  implements Player {

	public static final char MARK = 'O'; 
	private Cube cube;
	
	public Computer(Cube cube) {
		this.cube = cube;
	}
	
	@Override
	public boolean play(Point3D p) {
		Point3D coords = getNextMove(cube);
		cube.setBoxStatus(coords, MARK);
		return true;
	}
	
	private Point3D getNextMove(Cube cube) {
		Point3D bestMove = new Point3D(-1,-1,-1);
		int lowestScore = 100000;
		List<Point3D> availableMoves = cube.getAvailableMoves();
		for (Point3D toTest : availableMoves) {
		//for(int x = 0; x < Cube.CUBE_SIZE; x++) {
		//	for(int y = 0; y < Cube.CUBE_SIZE; y++) {
		//		for(int z = 0; z < Cube.CUBE_SIZE; z++) {
		//			Point3D toTest = new Point3D(x,y,z);
					if (cube.isFree(toTest)) {
						cube.setBoxStatus(toTest, Computer.MARK); //?????????/
						int moveValue = minMax(90, 100000, -100000,true);
						cube.setFree(toTest);
						System.out.println(toTest + " value added " + moveValue);
						if (moveValue < lowestScore) {
							bestMove = toTest;
							lowestScore = moveValue;
						}
					}
		//		}
		//	}
		}
		
		return bestMove;
	}

	private int minMax(int depth, int a, int b, boolean isMaximizer) {
		int currentScore = cube.evaluate();		
		
		if (currentScore == 1000 || currentScore == -1000) {
			System.out.println("Depth " + depth + " score " + currentScore );
			return currentScore;
		}
		if (depth == 0) {
			//System.out.println("Current score : "+ currentScore);
			return currentScore;
		}
		if (cube.hasMoreMoves() == false) {
			System.out.println("hasMoreMoves false "+0);
			return 0;
		}
		
		if (!isMaximizer) {
			int bestScore = 100000;
			List<Point3D> availableMoves = cube.getAvailableMoves();
			for (Point3D toTest : availableMoves) {
						if (cube.isFree(toTest)) {
							cube.setBoxStatus(toTest, Computer.MARK);							
							//System.out.println(cube);		//try{System.in.read();}catch(Exception e){}
							bestScore = Math.min(bestScore,minMax(depth-1,a,b, !isMaximizer));
							bestScore = bestScore+(depth*100);
							//System.out.println("bestScore MAX:"+ bestScore);
							a = Math.min(a, bestScore);
							cube.setFree(toTest);						
							if (b <= a) 
								break;							
				}
				if (b <= a) 
					break;
			}	
			return a;
			//return bestScore;
		}
		else {
			int bestScore = -100000;

			List<Point3D> availableMoves = cube.getAvailableMoves();
			for (Point3D toTest : availableMoves) {
						if (cube.isFree(toTest)) {
							cube.setBoxStatus(toTest, Human.MARK);							
							
							bestScore = Math.max(bestScore,minMax(depth-1,a,b, !isMaximizer));
							bestScore = bestScore-(depth*100);
						//	System.out.println("bestScore MIN:"+ bestScore);
							b = Math.max(b,bestScore);
							cube.setFree(toTest);
							
							if (b <= a) 
								break;					
				}
				if (b <= a) 
					break;					

			}
			return b;
		//	return bestScore;
		}
		//return 0;
	}

	
}
