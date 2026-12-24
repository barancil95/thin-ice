package thinice;

/** Scores a nonterminal position. Higher is better for the given AI. */
public interface Heuristic {

    /**
     * @param board position to score; must not be modified
     * @param ai    the side the AI plays, which is NOT necessarily the side to move
     */
    double evaluate(Board board, Piece ai);

    /** Name shown in the interface, such as "h1". */
    String getName();
}
