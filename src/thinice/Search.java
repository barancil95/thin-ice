package thinice;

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
        // TODO: to be written by the group
        throw new UnsupportedOperationException("Search.findBestMove is not implemented yet");
    }
}
