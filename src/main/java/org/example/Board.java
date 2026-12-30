package org.example;
import java.util.HashSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;

/*
    Information Expert (GRASP): Klasa przechowuje pełny stan wszystkich 64 pól
i odpowiada za jego bezpośrednią modyfikację (rozstawienie startowe, przesunięcie
pionka, zdjęcie zbitego pionka)

    Metoda snapshot() tworzy zewnętrzny
zrzut aktualnego stanu planszy (64-znakowy ciąg tekstowy), pozwalający na bezpieczne
przesyłanie stanu przez sieć i renderowanie w interfejsie bez udostępniania
wewnętrznej tablicy obiektów Field
*/
public class Board {
    public static final int SIZE = 8;
    private final Field[][] fields;

    public Board() {
        this.fields = new Field[SIZE][SIZE];
        for (int row = 0; row < SIZE; row++) {
            for (int col = 0; col < SIZE; col++) {
                fields[row][col] = new Field(new Position(row, col));
            }
        }
    }

    //Resetuje planszę i rozstawia 24 piony na ciemnych polach:
    public void initialize() {
        for (int row = 0; row < SIZE; row++) {
            for (int col = 0; col < SIZE; col++) {
                Field field = fields[row][col];
                field.setPiece(null);

                if (field.isDark()) {
                    if (row <= 2) {
                        field.setPiece(new Piece(Color.BLACK));
                    } else if (row >= 5) {
                        field.setPiece(new Piece(Color.WHITE));
                    }
                }
            }
        }
    }

    //zwraca obiekt pola o zadanej pozycji
    public Field getField(Position pos) {
        Objects.requireNonNull(pos, "Pozycja nie może być null");
        if (!pos.isValid()) {
            throw new IllegalArgumentException("Pozycja poza zakresem planszy: " + pos);
        }
        return fields[pos.getRow()][pos.getColumn()];
    }


    public void applyMove(Move move) {
        Objects.requireNonNull(move, "Ruch nie może być null");

        List<Position> path = move.getPath();
        Position startPos = path.get(0);
        Position endPos = move.getTo();

        Field startField = getField(startPos);
        if (startField.isEmpty()) {
            throw new IllegalStateException("Pole startowe jest puste: " + startPos);
        }

        Piece movingPiece = startField.getPiece();
        Set<Position> capturedPositions = new HashSet<>();

        for (int i = 0; i < path.size() - 1; i++) {
            Position from = path.get(i);
            Position to = path.get(i + 1);

            int dr = to.getRow() - from.getRow();
            int dc = to.getColumn() - from.getColumn();
            if (dr == 0 || Math.abs(dr) != Math.abs(dc)) {
                throw new IllegalStateException("Ruch musi przebiegać po przekątnej: " + from + " -> " + to);
            }

            if (!to.equals(startPos) && !getField(to).isEmpty()) {
                throw new IllegalStateException("Pole docelowe jest zajęte: " + to);
            }

            int stepRow = dr > 0 ? 1 : -1;
            int stepCol = dc > 0 ? 1 : -1;
            int row = from.getRow() + stepRow;
            int col = from.getColumn() + stepCol;
            int enemiesInSegment = 0;

            while (row != to.getRow() || col != to.getColumn()) {
                Position mid = new Position(row, col);
                if (!mid.equals(startPos)) {
                    Field midField = getField(mid);
                    if (!midField.isEmpty()) {
                        if (midField.getPiece().getColor() == movingPiece.getColor()) {
                            throw new IllegalStateException("Nie można przeskoczyć własnego pionka: " + mid);
                        }
                        if (!capturedPositions.add(mid)) {
                            throw new IllegalStateException("Nie można zbić ponownie tego samego pionka: " + mid);
                        }
                        enemiesInSegment++;
                        if (enemiesInSegment > 1) {
                            throw new IllegalStateException("Jeden skok może zbić najwyżej jednego przeciwnika.");
                        }
                    }
                }
                row += stepRow;
                col += stepCol;
            }
        }

        startField.setPiece(null);
        for (Position capturedPos : capturedPositions) {
            getField(capturedPos).setPiece(null);
        }
        getField(endPos).setPiece(movingPiece);

        // awansowanie pionka do damki
        int endRow = endPos.getRow();
        if (!movingPiece.isKing()
                && ((movingPiece.getColor() == Color.WHITE && endRow == 0)
                || (movingPiece.getColor() == Color.BLACK && endRow == SIZE - 1))) {
            movingPiece.promote();
        }
    }


    public String snapshot() {
        StringBuilder sb = new StringBuilder(SIZE * SIZE);
        for (int row = 0; row < SIZE; row++) {
            for (int col = 0; col < SIZE; col++) {
                Piece piece = fields[row][col].getPiece();
                sb.append(piece == null ? '.' : piece.toSymbol());
            }
        }
        return sb.toString();
    }
    
    public int countPieces(Color color) {
        if (color == null) {
            throw new IllegalArgumentException("Kolor nie może być null.");
        }
        int count = 0;
        for (int row = 0; row < SIZE; row++) {
            for (int col = 0; col < SIZE; col++) {
                Field field = fields[row][col];
                if (!field.isEmpty() && field.getPiece().getColor() == color) {
                    count++;
                }
            }
        }
        return count;
    }
}