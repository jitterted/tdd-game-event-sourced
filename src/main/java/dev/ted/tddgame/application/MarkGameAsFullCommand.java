package dev.ted.tddgame.application;

import dev.ted.tddgame.application.port.EventStore;
import dev.ted.tddgame.application.port.StoredEvent;
import dev.ted.tddgame.domain.GameCreated;
import dev.ted.tddgame.domain.GameHandle;
import dev.ted.tddgame.domain.GameIsFull;
import dev.ted.tddgame.domain.PlayerJoined;
import dev.ted.tddgame.jeslib.Event;
import dev.ted.tddgame.jeslib.Query;
import dev.ted.tddgame.jeslib.Result;
import org.jspecify.annotations.NonNull;

import java.util.List;

public class MarkGameAsFullCommand {
    private final EventStore eventStore;

    public MarkGameAsFullCommand(EventStore eventStore) {
        this.eventStore = eventStore;
    }

    public Result<Event, String> execute(MarkGameAsFullRequest request) {
        GameHandle gameHandle = request.gameHandle();
        List<StoredEvent> events = eventStore.fetch(queryFor(gameHandle));
        if (new MarkGameAsFullDecisionContext(events).isGameFull()) {
            return Result.success(new GameIsFull(gameHandle));
        }
        return Result.failure("Game '" + gameHandle.gameHandle() + "' is not currently full: has fewer than 4 players.");
    }

    private static @NonNull Query queryFor(GameHandle gameHandle) {
        return Query.or(
                Query.of(GameCreated.class, gameHandle),
                Query.of(PlayerJoined.class, gameHandle)
        );

    }

    record MarkGameAsFullRequest(GameHandle gameHandle) {}
}

@SuppressWarnings("ClassCanBeRecord")
class MarkGameAsFullDecisionContext {
    private final boolean gameFull;

    public MarkGameAsFullDecisionContext(List<StoredEvent> events) {
        gameFull = events.size() >= 5;
    }

    public boolean isGameFull() {
        return gameFull;
    }
}