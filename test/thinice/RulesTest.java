package thinice;

import java.util.Random;
import java.util.Set;

/** Rule checks without a test library. Run with the command in the README. */
public class RulesTest {
    private static int failures = 0;

    public static void main(String[] args) {
        Board start = new Board();
        check("X starts on B4", start.getPosition(Piece.X).toString().equals("B4"));
        check("O starts on F4", start.getPosition(Piece.O).toString().equals("F4"));
        check("X moves first", start.getTurn() == Piece.X);

        Board b = new Board();
        b.makeMove(Square.parse("A3"));
        b.makeMove(Square.parse("E3"));
        check("example: X moves", Set.copyOf(b.getLegalMoves(Piece.X)).equals(
                Set.of(sq("A2"), sq("A4"), sq("B2"), sq("B3"))));
        check("example: O has 7 moves", b.getLegalMoves(Piece.O).size() == 7);
        check("left squares are broken", b.isBroken(sq("B4")) && b.isBroken(sq("F4")));
        check("X to move again", b.getTurn() == Piece.X);

        String before = b.toString();
        for (String bad : new String[] {"B4", "A3", "E3", "C3", "G7"}) {
            boolean rejected = false;
            try {
                b.makeMove(sq(bad));
            } catch (IllegalArgumentException e) {
                rejected = true;
            }
            check("illegal " + bad + " rejected, state unchanged", rejected
                    && b.toString().equals(before) && b.getTurn() == Piece.X && b.getMoveCount() == 2);
        }
        check("bad input is not a square", Square.parse("H1") == null && Square.parse("A8") == null
                && Square.parse("A0") == null && Square.parse("") == null && Square.parse("A10") == null);

        Board copy = new Board(b);
        copy.makeMove(sq("A2"));
        check("copy is independent", b.toString().equals(before));

        Random random = new Random(1);
        boolean ok = true;
        boolean sawBothStuck = false;
        for (int i = 0; i < 20000; i++) {
            Board g = new Board();
            while (!g.isGameOver()) {
                ok &= g.getWinner() == null;
                var moves = g.getLegalMoves(g.getTurn());
                g.makeMove(moves.get(random.nextInt(moves.size())));
            }
            ok &= g.getMoveCount() <= 47 && g.getWinner() == g.getTurn().opponent();
            sawBothStuck |= g.getLegalMoves(Piece.X).isEmpty() && g.getLegalMoves(Piece.O).isEmpty();
        }
        check("20000 random games end correctly within 47 moves", ok);
        check("both-stuck endings were covered (side to move loses)", sawBothStuck);

        System.out.println(failures == 0 ? "ALL PASSED" : failures + " FAILED");
        if (failures > 0) System.exit(1);
    }

    private static Square sq(String s) {
        return Square.parse(s);
    }

    private static void check(String name, boolean passed) {
        System.out.println((passed ? "ok    " : "FAIL  ") + name);
        if (!passed) failures++;
    }
}
