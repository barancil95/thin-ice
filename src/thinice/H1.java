package thinice;

/** h1 (mobility): the AI's legal move count minus the opponent's legal move count. */
public class H1 implements Heuristic {

    @Override
    public double evaluate(Board board, Piece ai) {
        // TODO: to be written by the group
        throw new UnsupportedOperationException("H1.evaluate is not implemented yet");
    }

    @Override
    public String getName() {
        return "h1";
    }
}
