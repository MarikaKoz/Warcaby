package org.example;
import java.util.Objects;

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

        Position from = move.getFrom();
        Position to = move.getTo();

        Field sourceField = getField(from);
        Field targetField = getField(to);

        Piece movingPiece = sourceField.getPiece();
        if (movingPiece == null) {
            throw new IllegalStateException("Brak pionka na polu startowym: " + from);
        }

        // Usunięcie zbitego pionka w przypadku bicia pojedynczego (skok o 2 pola po przekątnej)
        if (Math.abs(to.getRow() - from.getRow()) == 2) {
            int midRow = (from.getRow() + to.getRow()) / 2;
            int midCol = (from.getColumn() + to.getColumn()) / 2;
            Field jumpedField = fields[midRow][midCol];
            jumpedField.setPiece(null);
        }

        sourceField.setPiece(null);
        targetField.setPiece(movingPiece);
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
}