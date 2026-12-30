package dev.ted.tddgame.application;

import dev.ted.tddgame.application.port.EventStore;
import dev.ted.tddgame.application.port.InMemoryEventStore;
import dev.ted.tddgame.application.port.StoredEvent;
import dev.ted.tddgame.domain.GameCreated;
import dev.ted.tddgame.domain.GameHandle;
import dev.ted.tddgame.jeslib.Event;
import dev.ted.tddgame.jeslib.Query;
import dev.ted.tddgame.jeslib.Result;

import java.util.List;

public class CreateGameCommand {

    private EventStore eventStore;

    public CreateGameCommand() {
    }

    @Deprecated
    public CreateGameCommand(EventStore eventStore) {
        this.eventStore = eventStore;
    }

    @Deprecated
    public static CreateGameCommand createForTest() {
        return new CreateGameCommand(new InMemoryEventStore());
    }

    public Result<Event, String> execute(String creator, String gameHandle, String titleOfGame) {
        Event event = new GameCreated(new GameHandle(gameHandle), titleOfGame, creator);
        eventStore.append(event);
        return Result.success(event);
    }

    public Result<Event, String> decide(CreateGameRequest request, List<StoredEvent> fetchResult) {
        Event event = new GameCreated(request.gameHandle(), request.titleOfGame(), request.creator());
        return Result.success(event);
    }

    @Deprecated // should examine the event store if need to see the events
    public List<StoredEvent> executionEvents() {
        return eventStore.loadEvents();
    }

    public Query queryFor(CreateGameRequest request) {
        return Query.empty();
    }
}
