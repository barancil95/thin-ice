package thinice;

/** Anything that can choose a move: a human or an AI. */
public interface Player {

    /** Chooses a move for the side to move. The board passed in must not be modified. */
    Square chooseMove(Board board);

    /** Short description shown in the interface. */
    String getName();
}
