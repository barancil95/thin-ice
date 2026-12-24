package thinice;

/** A board coordinate. Columns are A-G (0-6), rows are 1-7 (0-6, row 1 at the top). */
public record Square(int row, int col) {

    /** Parses text such as "B4" or "b4". Returns null if it is not a square on the board. */
    public static Square parse(String text) {
        if (text == null) return null;
        String s = text.trim();
        if (s.length() != 2) return null;
        int col = Character.toUpperCase(s.charAt(0)) - 'A';
        int row = s.charAt(1) - '1';
        Square square = new Square(row, col);
        return square.isOnBoard() ? square : null;
    }

    public boolean isOnBoard() {
        return row >= 0 && row < Board.SIZE && col >= 0 && col < Board.SIZE;
    }

    @Override
    public String toString() {
        return "" + (char) ('A' + col) + (row + 1);
    }
}
