package org.example;

import javax.swing.*;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridLayout;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.function.Consumer;

/**
 * Graficzny interfejs gry w warcaby oparty na Swing.
 * Logika filtrowania ścieżek po prefiksie jest wydzielona do metod statycznych.
 */
public class GuiView {
    private static final java.awt.Color LIGHT = new java.awt.Color(240, 220, 190);
    private static final java.awt.Color DARK = new java.awt.Color(150, 110, 75);
    private static final java.awt.Color SELECTED = new java.awt.Color(110, 155, 225);
    private static final java.awt.Color TARGET = new java.awt.Color(125, 190, 105);

    private final Consumer<Move> onMove;
    private final Runnable onResign;

    private JButton[][] squares;
    private JLabel colorLabel;
    private JLabel turnLabel;
    private JLabel messageLabel;
    private JButton resignButton;

    private Color myColor;
    private Color currentTurn;
    private String lastSnapshot;
    private List<Move> availableMoves = List.of();
    private final List<Position> selectedPrefix = new ArrayList<>();
    private boolean waitingForServer = false;
    private boolean active = true;
    private boolean gameFinished = false;

    public GuiView(Consumer<Move> onMove, Runnable onResign) {
        this.onMove = onMove;
        this.onResign = onResign;
        SwingUtilities.invokeLater(this::initUI);
    }

    private void initUI() {
        JFrame frame = new JFrame("Warcaby");
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setLayout(new BorderLayout(8, 8));

        // Górny pasek: kolor gracza i aktualna tura
        JPanel top = new JPanel(new GridLayout(1, 2));
        colorLabel = new JLabel("Twój kolor: -", SwingConstants.CENTER);
        turnLabel = new JLabel("Tura: -", SwingConstants.CENTER);
        top.add(colorLabel);
        top.add(turnLabel);
        frame.add(top, BorderLayout.NORTH);

        // Etykiety kolumn A-H i wierszy 8-1
        JPanel colLabels = new JPanel(new GridLayout(1, Board.SIZE));
        for (int col = 0; col < Board.SIZE; col++) {
            colLabels.add(new JLabel(String.valueOf((char) ('A' + col)), SwingConstants.CENTER));
        }
        JLabel corner = new JLabel();
        corner.setPreferredSize(new Dimension(24, 20));
        JPanel northLabels = new JPanel(new BorderLayout());
        northLabels.add(corner, BorderLayout.WEST);
        northLabels.add(colLabels, BorderLayout.CENTER);

        JPanel rowLabels = new JPanel(new GridLayout(Board.SIZE, 1));
        rowLabels.setPreferredSize(new Dimension(24, 0));
        for (int row = 0; row < Board.SIZE; row++) {
            rowLabels.add(new JLabel(String.valueOf(Board.SIZE - row), SwingConstants.CENTER));
        }

        // Plansza 8x8
        JPanel boardPanel = new JPanel(new GridLayout(Board.SIZE, Board.SIZE));
        squares = new JButton[Board.SIZE][Board.SIZE];
        Font pieceFont = new Font(Font.SANS_SERIF, Font.BOLD, 18);

        for (int row = 0; row < Board.SIZE; row++) {
            for (int col = 0; col < Board.SIZE; col++) {
                Position pos = new Position(row, col);
                JButton button = new JButton();
                button.setPreferredSize(new Dimension(64, 64));
                button.setFont(pieceFont);
                button.setOpaque(true);
                button.setBorder(BorderFactory.createLineBorder(java.awt.Color.DARK_GRAY));
                button.addActionListener(e -> handleSquareClick(pos));
                squares[row][col] = button;
                boardPanel.add(button);
            }
        }

        JPanel boardWrapper = new JPanel(new BorderLayout());
        boardWrapper.add(northLabels, BorderLayout.NORTH);
        boardWrapper.add(rowLabels, BorderLayout.WEST);
        boardWrapper.add(boardPanel, BorderLayout.CENTER);
        frame.add(boardWrapper, BorderLayout.CENTER);

        // Dolny pasek: komunikaty i poddanie
        JPanel bottom = new JPanel(new BorderLayout(8, 0));
        messageLabel = new JLabel("Łączenie z serwerem...", SwingConstants.CENTER);
        resignButton = new JButton("Poddaj");
        resignButton.addActionListener(e -> {
            if (active && onResign != null) {
                onResign.run();
            }
        });
        bottom.add(messageLabel, BorderLayout.CENTER);
        bottom.add(resignButton, BorderLayout.EAST);
        frame.add(bottom, BorderLayout.SOUTH);

        refreshBoard();
        frame.pack();
        frame.setLocationRelativeTo(null);
        frame.setVisible(true);
    }

    public void setColor(Color color) {
        SwingUtilities.invokeLater(() -> {
            this.myColor = color;
            colorLabel.setText("Twój kolor: " + colorName(color));
            refreshBoard();
        });
    }

    public void displayMessage(String message) {
        SwingUtilities.invokeLater(() -> {
            if (message != null && !message.isBlank()) {
                messageLabel.setText(message);
            }
        });
    }

    public void updateState(String snapshot, Color turn, List<Move> moves) {
        List<Move> safeMoves = moves == null ? List.of() : List.copyOf(moves);
        SwingUtilities.invokeLater(() -> {
            this.lastSnapshot = snapshot;
            this.currentTurn = turn;
            this.availableMoves = safeMoves;
            this.selectedPrefix.clear();
            this.waitingForServer = false;
            turnLabel.setText("Tura: " + colorName(turn));
            if (!gameFinished) {
            this.active = true;
            }
            refreshBoard();
        });
    }

    public void finish(Game.GameStatus status) {
        SwingUtilities.invokeLater(() -> {
            if (status == null || status == Game.GameStatus.IN_PROGRESS) {
                return;
            }
            this.active = false;
            this.gameFinished = true;
            this.selectedPrefix.clear();
            turnLabel.setText("Koniec gry");
            messageLabel.setText(switch (status) {
                case WHITE_WIN -> "Koniec gry: wygrywają BIAŁE.";
                case BLACK_WIN -> "Koniec gry: wygrywają CZARNE.";
                case DRAW -> "Koniec gry: REMIS.";
                default -> "";
            });
            refreshBoard();
        });
    }

    public void disableInput() {
        SwingUtilities.invokeLater(() -> {
            this.active = false;
            this.selectedPrefix.clear();
            refreshBoard();
        });
    }

    private void handleSquareClick(Position clicked) {
        if (!isBoardInteractive()) {
            return;
        }

        List<Position> candidate = new ArrayList<>(selectedPrefix);
        candidate.add(clicked);
        List<Move> matches = filterMovesByPrefix(availableMoves, candidate);

        if (!matches.isEmpty()) {
            for (Move move : matches) {
                if (move.getPath().equals(candidate)) {
                    selectedPrefix.clear();
                    waitingForServer = true;
                    refreshBoard();
                    if (onMove != null) {
                        onMove.accept(move);
                    }
                    return;
                }
            }
            selectedPrefix.add(clicked);
        } else {
            selectedPrefix.clear();
            if (!filterMovesByPrefix(availableMoves, List.of(clicked)).isEmpty()) {
                selectedPrefix.add(clicked);
            }
        }
        refreshBoard();
    }

    private boolean isBoardInteractive() {
        return active && !waitingForServer && myColor != null
                && myColor == currentTurn && !availableMoves.isEmpty();
    }

    private void refreshBoard() {
        boolean interactive = isBoardInteractive();
        resignButton.setEnabled(active);

        Set<Position> nextTargets = (interactive && !selectedPrefix.isEmpty())
                ? getNextPositions(availableMoves, selectedPrefix)
                : Set.of();
        boolean validSnapshot = lastSnapshot != null && lastSnapshot.length() == Board.SIZE * Board.SIZE;

        for (int row = 0; row < Board.SIZE; row++) {
            for (int col = 0; col < Board.SIZE; col++) {
                Position pos = new Position(row, col);
                JButton button = squares[row][col];

                if (nextTargets.contains(pos)) {
                    button.setBackground(TARGET);
                } else if (selectedPrefix.contains(pos)) {
                    button.setBackground(SELECTED);
                } else {
                    button.setBackground((row + col) % 2 == 1 ? DARK : LIGHT);
                }

                button.setEnabled(interactive);

                if (validSnapshot) {
                    char symbol = lastSnapshot.charAt(row * Board.SIZE + col);
                    button.setText(switch (symbol) {
                        case 'W' -> "W";
                        case 'w' -> "WD";
                        case 'B' -> "B";
                        case 'b' -> "BD";
                        default -> "";
                    });
                    button.setForeground(symbol == 'W' || symbol == 'w'
                            ? java.awt.Color.WHITE
                            : java.awt.Color.BLACK);
                } else {
                    button.setText("");
                }
            }
        }
    }

    private String colorName(Color color) {
        if (color == null) {
            return "-";
        }
        return color == Color.WHITE ? "BIAŁE" : "CZARNE";
    }

    // ---- Czysta logika wyboru ścieżki (do testowania bez JFrame) ----

    public static List<Move> filterMovesByPrefix(List<Move> moves, List<Position> prefix) {
        if (moves == null || moves.isEmpty()) {
            return List.of();
        }
        if (prefix == null || prefix.isEmpty()) {
            return List.copyOf(moves);
        }

        List<Move> result = new ArrayList<>();
        for (Move move : moves) {
            List<Position> path = move.getPath();
            if (path.size() >= prefix.size() && path.subList(0, prefix.size()).equals(prefix)) {
                result.add(move);
            }
        }
        return List.copyOf(result);
    }

    public static Set<Position> getNextPositions(List<Move> moves, List<Position> prefix) {
        List<Position> safePrefix = prefix == null ? List.of() : prefix;
        Set<Position> next = new HashSet<>();
        int nextIndex = safePrefix.size();

        for (Move move : filterMovesByPrefix(moves, safePrefix)) {
            if (move.getPath().size() > nextIndex) {
                next.add(move.getPath().get(nextIndex));
            }
        }
        return next;
    }
}