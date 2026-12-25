package thinice;

import java.util.List;

/** h2: our own heuristic. */
public class H2 implements Heuristic {

    @Override
    public double evaluate(Board board, Piece ai) {
     List<Square> oneToMove = board.getLegalMoves(ai);
        List<Square> opponent = board.getLegalMoves(ai.opponent());
        int first = oneToMove.size();
        int second = opponent.size(); 
        int mobility = first-second;
        int center = centerDist(board.getPosition(ai.opponent())) - centerDist(board.getPosition(ai));

        return Double.valueOf(1*mobility + 1.5*center);
    }

    private int centerDist(Square s) {
    return Math.max(Math.abs(s.row() - 3), Math.abs(s.col() - 3));
}
    @Override
    public String getName() {
        return "h2";
    }
}
