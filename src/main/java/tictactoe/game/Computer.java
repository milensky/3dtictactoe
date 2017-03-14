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
			int currentScore = minimax2(3,Human.MARK, Integer.MIN_VALUE, Integer.MAX_VALUE);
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
						//bestScore= Math.min(bestScore,minMax(depth-1,a,b, !isMaximizer));
						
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
	         // Gameover or depth reached, evaluate score
	         score = cube.evaluate();
	         return score;

	      } else {
	         for (Point3D move : nextMoves) {	            
	        	cube.setBoxStatus(move, player);
	            if (player == Computer.MARK) {  // O is maximizing player
	               score = minimax(depth - 1, Human.MARK, alpha, beta)[0];
	               if (score > alpha) {
	                  alpha = score;
	               }
	            } else {  // X is minimizing player
	               score = minimax(depth - 1, Computer.MARK, alpha, beta)[0];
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
   
	   private int[] minimax(int depth, char player, int alpha, int beta) {
		      // Generate possible next moves in a list of int[2] of {row, col}.
		      List<Point3D> nextMoves = cube.getAvailableMoves();
		 
		      // mySeed is maximizing; while oppSeed is minimizing
		      int score;
		      Point3D bestMove = new Point3D(-1, -1, -1);
		 
		      if (nextMoves.isEmpty() || depth == 0) {
		         // Gameover or depth reached, evaluate score
		         score = cube.evaluate();
		         return new int[] {score, bestMove.getX(), bestMove.getY(), bestMove.getZ()};

		      } else {
		         for (Point3D move : nextMoves) {
		            // try this move for the current "player"
		        	 cube.setBoxStatus(move, player);
		            //cells[move[0]][move[1]].content = player;
		            if (player == Computer.MARK) {  // mySeed (computer) is maximizing player
		               score = minimax(depth - 1, Human.MARK, alpha, beta)[0];
		               if (score > alpha) {
		                  alpha = score;
		                  bestMove = move;
		               }
		            } else {  // oppSeed is minimizing player
		               score = minimax(depth - 1, Computer.MARK, alpha, beta)[0];
		               if (score < beta) {
		                  beta = score;
		                  bestMove = move;
		               }
		            }
		            // undo move
		            cube.setFree(move);
		            // cut-off
		            if (alpha >= beta) break;
		         }
		         return new int[] {(player == Computer.MARK) ? alpha : beta, bestMove.getX(), bestMove.getY(), bestMove.getZ()};
		      }
		   }
	
}
