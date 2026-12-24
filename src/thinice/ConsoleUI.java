package thinice;

import java.util.Locale;
import java.util.Scanner;

/** All console input and output. */
public class ConsoleUI {

    /** Thrown when the user types quit or the input ends. */
    public static class QuitException extends RuntimeException {
    }

    private final Scanner in = new Scanner(System.in);

    public void println(String text) {
        System.out.println(text);
    }

    public String readLine(String prompt) {
        System.out.print(prompt);
        System.out.flush();
        if (!in.hasNextLine()) throw new QuitException();
        String line = in.nextLine().trim();
        if (line.equalsIgnoreCase("quit")) throw new QuitException();
        return line;
    }

    /** Asks until the user enters a whole number in [min, max]. */
    public int readInt(String prompt, int min, int max) {
        while (true) {
            try {
                int value = Integer.parseInt(readLine(prompt));
                if (value >= min && value <= max) return value;
            } catch (NumberFormatException e) {
                // fall through to the message below
            }
            println("Enter a number from " + min + " to " + max + ".");
        }
    }

    public void showBoard(Board board, Player current) {
        println("");
        println(board.toString());
        if (!board.isGameOver()) {
            println("Move " + (board.getMoveCount() + 1) + " - turn: "
                    + board.getTurn() + " [" + current.getName() + "]");
        }
    }

    public void showDecision(Piece piece, String heuristic, int depth, SearchResult result, double seconds) {
        println(String.format(Locale.US, "%s decision: heuristic=%s depth=%d score=%s move=%s time=%.3fs",
                piece, heuristic, depth, result.score(), result.move(), seconds));
    }

    public void showResult(Board board, Player x, Player o) {
        Piece winner = board.getWinner();
        println("GAME OVER after " + board.getMoveCount() + " moves: "
                + winner.opponent() + " has no legal move.");
        println("WINNER: " + winner + " [" + (winner == Piece.X ? x : o).getName() + "]");
        showLongestTime(Piece.X, x);
        showLongestTime(Piece.O, o);
    }

    private void showLongestTime(Piece piece, Player player) {
        if (player instanceof AIPlayer ai) {
            println(String.format(Locale.US, "Longest move time for %s [%s]: %.3fs",
                    piece, ai.getName(), ai.getLongestSeconds()));
        }
    }
}
