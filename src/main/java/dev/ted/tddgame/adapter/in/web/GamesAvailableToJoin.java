package dev.ted.tddgame.adapter.in.web;

import dev.ted.tddgame.domain.GameHandle;
import dev.ted.tddgame.domain.Username;
import org.jspecify.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.StringJoiner;

public class GamesAvailableToJoin {
    private final List<AvailableGame> availableGames = new ArrayList<>();

    public void add(AvailableGame availableGame) {
        availableGames.add(availableGame);
    }

    public List<AvailableGame> games() {
        return List.copyOf(availableGames);
    }

    public void addPlayer(GameHandle gameHandle, Username username) {
        for (AvailableGame availableGame : availableGames) {
            if (availableGame.gameHandle().equals(gameHandle.gameHandle())) {
                availableGame.players().add(username.username());
            }
        }
    }

    @Override
    public String toString() {
        return new StringJoiner(", ", GamesAvailableToJoin.class.getSimpleName() + "[", "]")
                .add("availableGames=" + availableGames)
                .toString();
    }

    @Override
    public boolean equals(@Nullable Object o) {
        if (o == null || getClass() != o.getClass()) return false;
        GamesAvailableToJoin that = (GamesAvailableToJoin) o;
        return Objects.equals(availableGames, that.availableGames);
    }

    @Override
    public int hashCode() {
        return availableGames.hashCode();
    }

    public record AvailableGame(String gameHandle, String title, List<String> players) {}

}
