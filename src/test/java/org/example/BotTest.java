package org.example;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

class BotTest {

    private Bot bot;

    @BeforeEach
    void setUp() {
        bot = new Bot();
    }

    @Test
    void shouldReturnEmptyForEmptyListOrNull() {
        assertTrue(bot.chooseMove(List.of()).isEmpty());
        assertTrue(bot.chooseMove(null).isEmpty());
    }

    @Test
    void shouldChooseTheOnlyAvailableMove() {
        Move move = new Move(Position.fromNotation("A3"), Position.fromNotation("B4"));
        Optional<Move> chosen = bot.chooseMove(List.of(move));

        assertEquals(Optional.of(move), chosen);
    }

    @Test
    void shouldChooseOnlyMovesFromTheProvidedList() {
        List<Move> legalMoves = List.of(
                new Move(Position.fromNotation("A3"), Position.fromNotation("B4")),
                new Move(Position.fromNotation("C3"), Position.fromNotation("D4")),
                new Move(Position.fromNotation("E3"), Position.fromNotation("F4"))
        );

        for (int i = 0; i < 20; i++) {
            Optional<Move> chosen = bot.chooseMove(legalMoves);
            assertTrue(chosen.isPresent());
            assertTrue(legalMoves.contains(chosen.get()));
        }
    }
}