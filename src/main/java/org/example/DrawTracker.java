package org.example;

import java.util.HashMap;
import java.util.Map;

public class DrawTracker {

    private static final int KING_MOVE_LIMIT = 15;

    private int quietKingMoves = 0;
    private final Map<String, Integer> repetitions = new HashMap<>();

    // Zapis stanu planszy i aktualizacja licznika
    public void record(String snapshot, boolean quietKingMove) {
        quietKingMoves = quietKingMove ? quietKingMoves + 1 : 0;

        int count = repetitions.getOrDefault(snapshot, 0);
        repetitions.put(snapshot, count + 1);
    }

    // Sprawdzenie warunków remisu
    public boolean isDraw() {
        return quietKingMoves >= KING_MOVE_LIMIT || repetitions.values().stream().anyMatch(count -> count >= 3);
    }
}