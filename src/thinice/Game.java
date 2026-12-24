package thinice;

/** Runs one game between two players. */
public class Game {
    private final Board board = new Board();
    private final Player x;
    private final Player o;
    private final ConsoleUI ui;

    public Game(Player x, Player o, ConsoleUI ui) {
        this.x = x;
        this.o = o;
        this.ui = ui;
    }

    /** Plays until one side cannot move and returns the winner. */
    public Piece play() {
        while (!board.isGameOver()) {
            Player current = board.getTurn() == Piece.X ? x : o;
            ui.showBoard(board, current);
            Piece mover = board.getTurn();
            Square to = current.chooseMove(new Board(board));
            Square from = board.getPosition(mover);
            board.makeMove(to);
            ui.println(mover + " moved " + from + " -> " + to);
        }
        ui.showBoard(board, null);
        ui.showResult(board, x, o);
        return board.getWinner();
    }
}
