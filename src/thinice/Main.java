package thinice;

/** Entry point: asks for the mode and the settings of each AI, then starts the game. */
public class Main {
    private static final int MAX_DEPTH = 47; // a game never lasts longer than this

    public static void main(String[] args) {
        ConsoleUI ui = new ConsoleUI();
        try {
            ui.println("=== THIN ICE ===");
            ui.println("1. Human vs. human");
            ui.println("2. Human vs. AI");
            ui.println("3. AI vs. AI");
            int mode = ui.readInt("Mode (1-3): ", 1, 3);

            boolean xIsHuman = mode == 1;
            boolean oIsHuman = mode == 1;
            if (mode == 2) {
                xIsHuman = ui.readInt("Human plays 1) X (first) or 2) O (second): ", 1, 2) == 1;
                oIsHuman = !xIsHuman;
            }
            Player x = createPlayer(ui, Piece.X, xIsHuman);
            Player o = createPlayer(ui, Piece.O, oIsHuman);
            new Game(x, o, ui).play();
        } catch (ConsoleUI.QuitException e) {
            ui.println("\nGame ended by the user.");
        } catch (UnsupportedOperationException e) {
            ui.println(e.getMessage());
        }
    }

    private static Player createPlayer(ConsoleUI ui, Piece piece, boolean human) {
        if (human) return new HumanPlayer(ui);
        int h = ui.readInt("Heuristic for AI " + piece + " (1-3): ", 1, 3);
        int depth = ui.readInt("Search depth for AI " + piece + " in plies (1-" + MAX_DEPTH + "): ", 1, MAX_DEPTH);
        Heuristic heuristic = switch (h) {
            case 1 -> new H1();
            case 2 -> new H2();
            default -> new H3();
        };
        return new AIPlayer(heuristic, depth, ui);
    }
}
