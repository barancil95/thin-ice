package thinice;

import java.util.ArrayList;
import java.util.List;

/** Complete game state: broken squares, both pieces and the side to move. */
public class Board {
    public static final int SIZE = 7;

    private final boolean[][] broken = new boolean[SIZE][SIZE];
    private Square xPosition = Square.parse("B4");
    private Square oPosition = Square.parse("F4");
    private Piece turn = Piece.X;
    private int moveCount = 0;

    /** Creates the initial position. */
    public Board() {
    }

    /** Creates an independent copy; changing the copy never changes the original. */
    public Board(Board other) {
        for (int r = 0; r < SIZE; r++) {
            broken[r] = other.broken[r].clone();
        }
        xPosition = other.xPosition;
        oPosition = other.oPosition;
        turn = other.turn;
        moveCount = other.moveCount;
    }

    public Piece getTurn() {
        return turn;
    }

    public int getMoveCount() {
        return moveCount;
    }

    public Square getPosition(Piece piece) {
        return piece == Piece.X ? xPosition : oPosition;
    }

    public boolean isBroken(Square s) {
        return broken[s.row()][s.col()];
    }

    /** True if the square is on the board, not broken and not occupied. */
    public boolean isEmpty(Square s) {
        return s.isOnBoard() && !isBroken(s) && !s.equals(xPosition) && !s.equals(oPosition);
    }

    /** Squares the given piece could move to, regardless of whose turn it is. */
    public List<Square> getLegalMoves(Piece piece) {
        List<Square> moves = new ArrayList<>();
        Square from = getPosition(piece);
        for (int dr = -1; dr <= 1; dr++) {
            for (int dc = -1; dc <= 1; dc++) {
                Square to = new Square(from.row() + dr, from.col() + dc);
                if (isEmpty(to)) moves.add(to);
            }
        }
        return moves;
    }

    /** True if the side to move may move to the given square. */
    public boolean isLegalMove(Square to) {
        return to != null && getLegalMoves(turn).contains(to);
    }

    /**
     * Moves the side to move, breaks the square it leaves and passes the turn.
     * An illegal move throws and leaves the board unchanged.
     */
    public void makeMove(Square to) {
        if (!isLegalMove(to)) {
            throw new IllegalArgumentException("Illegal move for " + turn + ": " + to);
        }
        Square from = getPosition(turn);
        broken[from.row()][from.col()] = true;
        if (turn == Piece.X) xPosition = to;
        else oPosition = to;
        turn = turn.opponent();
        moveCount++;
    }

    /** The game is over when the side to move has no legal move. */
    public boolean isGameOver() {
        return getLegalMoves(turn).isEmpty();
    }

    /** The winner, or null if the game is still going. The side that cannot move loses. */
    public Piece getWinner() {
        return isGameOver() ? turn.opponent() : null;
    }

    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder("    A B C D E F G\n");
        for (int r = 0; r < SIZE; r++) {
            sb.append("  ").append(r + 1);
            for (int c = 0; c < SIZE; c++) {
                Square s = new Square(r, c);
                char mark = '.';
                if (s.equals(xPosition)) mark = 'X';
                else if (s.equals(oPosition)) mark = 'O';
                else if (isBroken(s)) mark = '#';
                sb.append(' ').append(mark);
            }
            sb.append('\n');
        }
        return sb.toString();
    }
}
