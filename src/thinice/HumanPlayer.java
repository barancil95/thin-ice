package thinice;

/** Reads moves from the console and asks again until the move is legal. */
public class HumanPlayer implements Player {
    private final ConsoleUI ui;

    public HumanPlayer(ConsoleUI ui) {
        this.ui = ui;
    }

    @Override
    public Square chooseMove(Board board) {
        while (true) {
            String input = ui.readLine("Move for " + board.getTurn() + " (e.g. A3, or quit): ");
            Square to = Square.parse(input);
            if (to == null) {
                ui.println("Invalid input. Enter a column A-G and a row 1-7.");
            } else if (!board.isLegalMove(to)) {
                ui.println("Illegal move: " + to + ". Legal moves: " + board.getLegalMoves(board.getTurn()));
            } else {
                return to;
            }
        }
    }

    @Override
    public String getName() {
        return "Human";
    }
}
