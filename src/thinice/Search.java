package thinice;

import java.util.List;

/** Minimax with alpha-beta pruning. */
public class Search {

    /**
     * Chooses a move for the side to move on the given board.
     *
     * @param board     current position, never already over; must be unchanged on return
     * @param depth     depth limit in plies, at least 1
     * @param heuristic used to score nonterminal positions at the depth limit
     * @return a legal move (never null) and its score from the AI's perspective
     */
    public SearchResult findBestMove(Board board, int depth, Heuristic heuristic) {
        Piece ai = board.getTurn();
        List<Square> moves = board.getLegalMoves(ai);
        Square bestMove = moves.get(0);
        double best = Double.NEGATIVE_INFINITY;
        for (Square move : moves) {
            Board child = new Board(board);
            child.makeMove(move);
            double score = alphaBeta(child, depth - 1, best, Double.POSITIVE_INFINITY, heuristic, ai);
            if (score > best) {
                best = score;
                bestMove = move;
            }
        }
        return new SearchResult(bestMove, best);
    }

    private double alphaBeta(Board board, int depth, double alpha, double beta, Heuristic heuristic, Piece ai) {
        if (board.isGameOver()) {
            return board.getWinner() == ai ? Double.POSITIVE_INFINITY : Double.NEGATIVE_INFINITY;
        }
        if (depth == 0) {
            return heuristic.evaluate(board, ai);
        }
        boolean max = board.getTurn() == ai;
        double best = max ? Double.NEGATIVE_INFINITY : Double.POSITIVE_INFINITY;
        for (Square move : board.getLegalMoves(board.getTurn())) {
            Board child = new Board(board);
            child.makeMove(move);
            double score = alphaBeta(child, depth - 1, alpha, beta, heuristic, ai);
            if (max) {
                best = Math.max(best, score);
                alpha = Math.max(alpha, best);
            } else {
                best = Math.min(best, score);
                beta = Math.min(beta, best);
            }
            if (alpha >= beta) break;
        }
        return best;
    }
}
