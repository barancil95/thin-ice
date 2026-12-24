package thinice;

/** The two sides. X always moves first. */
public enum Piece {
    X, O;

    public Piece opponent() {
        return this == X ? O : X;
    }
}
