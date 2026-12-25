package thinice;

/** h3: our own heuristic. */
public class H3 implements Heuristic {

    @Override
    public double evaluate(Board board, Piece ai) {
         int[][] aiDistance = distances(board, board.getPosition(ai));
          int[][] opponentDistance = distances(board, board.getPosition(ai.opponent()));
        boolean aiMovesNext = board.getTurn() == ai;

        int territory = 0;
        for (int r = 0; r < Board.SIZE; r++) {
            for (int c = 0; c < Board.SIZE; c++) {
                int mine = aiDistance[r][c];
                int theirs = opponentDistance[r][c];
                if (mine < theirs) territory++;
                else if (theirs < mine) territory--;
                
                else if (mine != UNREACHABLE) territory += aiMovesNext ? 1 : -1;
            }
        }
        return territory;
    }
private int[][] distances(Board board, Square start) {
        int[][] distance = new int[Board.SIZE][Board.SIZE];
        for (int[] row : distance) Arrays.fill(row, UNREACHABLE);
        
        Queue<Square> queue = new ArrayDeque<>();
        queue.add(start);
        while (!queue.isEmpty()) {
            Square from = queue.remove();
            int next = from.equals(start) ? 1 : distance[from.row()][from.col()] + 1;
            for (int dr = -1; dr <= 1; dr++) {
                for (int dc = -1; dc <= 1; dc++) {
                    Square to = new Square(from.row() + dr, from.col() + dc);
                    if (board.isEmpty(to) && distance[to.row()][to.col()] == UNREACHABLE) {
                        distance[to.row()][to.col()] = next;
                        queue.add(to);
                    }
                }
            }
        }
        return distance;
    }

    @Override
    public String getName() {
        return "h3";
    }
}
