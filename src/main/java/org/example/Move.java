package org.example;

import java.util.Arrays;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

public class Move {
    //reprezentuje pełny ruch lub całą sekwencję wielokrotnego bicia
    private final List<Position> path;

    public Move(Position from, Position to) {
        this(Arrays.asList(from, to));
    }

    public Move(List<Position> path) {
        if (path == null || path.size() < 2) {
            throw new IllegalArgumentException("Ruch musi zawierać co najmniej 2 pozycje.");
        }
        for (Position position : path) {
            if (position == null) {
                throw new IllegalArgumentException("Pozycja w ścieżce ruchu nie może być null");
            }
        }
        this.path = List.copyOf(path);
    }

    public Position getFrom() {
        return path.get(0);
    }

    public Position getTo() {
        return path.get(path.size() - 1);
    }

    public List<Position> getPath() {
        return path;
    }
    
    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof Move other)) {
            return false;
        }
        return Objects.equals(path, other.path);
    }

    @Override
    public int hashCode() {
        return Objects.hash(path);
    }

    @Override
    public String toString() {
        return path.stream()
                .map(Position::toNotation)
                .collect(Collectors.joining("-"));
    }
}
