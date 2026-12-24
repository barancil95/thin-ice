package thinice;

/** Runs the search with its own depth and heuristic, and records and shows each decision. */
public class AIPlayer implements Player {
    private final Search search = new Search();
    private final Heuristic heuristic;
    private final int depth;
    private final ConsoleUI ui;
    private double longestSeconds = 0;

    public AIPlayer(Heuristic heuristic, int depth, ConsoleUI ui) {
        if (depth < 1) throw new IllegalArgumentException("Depth must be at least 1");
        this.heuristic = heuristic;
        this.depth = depth;
        this.ui = ui;
    }

    @Override
    public Square chooseMove(Board board) {
        ui.println(board.getTurn() + " is thinking...");
        long start = System.nanoTime();
        SearchResult result = search.findBestMove(new Board(board), depth, heuristic);
        double seconds = (System.nanoTime() - start) / 1e9;
        longestSeconds = Math.max(longestSeconds, seconds);
        ui.showDecision(board.getTurn(), heuristic.getName(), depth, result, seconds);
        return result.move();
    }

    /** Longest time taken to choose a move so far, in seconds. */
    public double getLongestSeconds() {
        return longestSeconds;
    }

    @Override
    public String getName() {
        return "AI (" + heuristic.getName() + ", depth " + depth + ")";
    }
}
