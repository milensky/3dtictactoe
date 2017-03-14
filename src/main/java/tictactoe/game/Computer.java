package tictactoe.game;

import java.util.Collections;
import java.util.List;

import org.springframework.scripting.bsh.BshScriptUtils.BshExecutionException;

import tictactoe.game.model.Cube;
import tictactoe.game.model.Point3D;


public class Computer  implements Player {

	public static final char MARK = 'O'; 
	private static int itcount = 0;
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
		int bestScore = Integer.MIN_VALUE;
		List<Point3D> availableMoves = cube.getAvailableMoves();
		Collections.shuffle(availableMoves);
		itcount=0;
		for (Point3D toTest : availableMoves) {			
			cube.setBoxStatus(toTest, Computer.MARK); 
			//int currentScore = minMax(2, Integer.MIN_VALUE, Integer.MAX_VALUE,false);
			int currentScore = minimax2(2,Human.MARK, Integer.MIN_VALUE, Integer.MAX_VALUE);
			cube.setFree(toTest);
			System.out.println(toTest + " value added " + currentScore);
			if (currentScore > bestScore) {
				bestMove = toTest;
				bestScore = currentScore;
			}			
		}	
		System.out.println("Picked move" + bestMove + " Score "+ bestScore);
		return bestMove;
	}

	private int minMax(int depth, int a, int b, boolean isMaximizer) {					
		List<Point3D> availableMoves = cube.getAvailableMoves();
	//	Collections.shuffle(availableMoves);
		itcount++;
		int bestScore = isMaximizer ? Integer.MIN_VALUE : Integer.MAX_VALUE;
		int currentScore = cube.evaluate();
		if (availableMoves.isEmpty()  || depth == 0) {
			return currentScore;
		}
		else {	
			if (!isMaximizer) {	
				for (Point3D toTest : availableMoves) {
						cube.setBoxStatus(toTest, Human.MARK);
						//System.out.println("minimizer: " +  itcount + " @depth "  + depth);		
												
						currentScore = minMax(depth-1,a,b, !isMaximizer);
						cube.setFree(toTest);
						if (currentScore < b) {
							b = currentScore;											
						}
						//bestScore = bestScore-(depth*100);												
						if (a >= b) 
							break;
				}
				return b;
				//return bestScore;
			}
			else {
				for (Point3D toTest : availableMoves) {
						cube.setBoxStatus(toTest, Computer.MARK);					
						
						//System.out.println("maximizer: "+itcount + " @depth "  + depth);
						
						currentScore = minMax(depth-1,a,b, !isMaximizer);
						cube.setFree(toTest);
						if (currentScore > a) {
							a = currentScore;														
						}						
						//bestScore = bestScore+(depth*100);																		
						if (a >= b) 
							break;						
				}
				return a;
				//return bestScore;
			}
		}
	}

   private int minimax2(int depth, char player, int alpha, int beta) {		    
	      List<Point3D> nextMoves = cube.getAvailableMoves();
	 
	      // Computer O is maximizing; while Human X is minimizing
	      int score;		     
	 
	      if (nextMoves.isEmpty() || depth == 0) {
	         score = cube.evaluate();
	         return score;

	      } else {
	         for (Point3D move : nextMoves) {	            
	        	cube.setBoxStatus(move, player);
	            if (player == Computer.MARK) {  // O is the maximizing player
	               score = minimax2(depth - 1, Human.MARK, alpha, beta);
	               if (score > alpha) {
	                  alpha = score;
	               }
	            } else {  // X is the minimizing player (Human)
	               score = minimax2(depth - 1, Computer.MARK, alpha, beta);
	               if (score < beta) {
	                  beta = score;
	               }
	            }
	            // undo move
	            cube.setFree(move);
	            // cut-off
	            if (alpha >= beta) break;
	         }
	         int ret = (player == Computer.MARK) ? alpha : beta;
	         return ret;
	      }
	   }
   
	
	
}
