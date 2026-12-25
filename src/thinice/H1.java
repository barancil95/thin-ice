package thinice;


import java.util.List;

/** h1 (mobility): the AI's legal move count minus the opponent's legal move count. */
public class H1 implements Heuristic {

    @Override
    public double evaluate(Board board, Piece ai) {
        List<Square> oneToMove = board.getLegalMoves(ai);
        List<Square> opponent = board.getLegalMoves(ai.opponent());
        int first = oneToMove.size();
        int second = opponent.size();
        return Double.valueOf(first-second);

        
    }

    @Override
    public String getName() {
        return "h1";
    }
}
