package org.example;

import java.util.List;
import java.util.Optional;
import java.util.Random;

/*
Prosty bot losujący legalny ruch z przekazanej listy.
*/
public class Bot {
    private final Random random;

    public Bot() {
        this.random = new Random();
    }

    public Optional<Move> chooseMove(List<Move> moves) {
        if (moves == null || moves.isEmpty()) {
            return Optional.empty();
        }
        return Optional.of(moves.get(random.nextInt(moves.size())));
    }
}