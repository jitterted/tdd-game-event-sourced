package dev.ted.tddgame.jeslib;

import dev.ted.tddgame.application.CreateGameCommand;
import dev.ted.tddgame.application.CreateGameRequest;
import dev.ted.tddgame.application.JoinGameCommand;
import dev.ted.tddgame.application.JoinGameRequest;
import dev.ted.tddgame.application.port.EventStore;
import dev.ted.tddgame.application.port.StoredEvent;

import java.util.List;

public class CommandExecutor {
    private final EventStore eventStore;

    public CommandExecutor(EventStore eventStore) {
        this.eventStore = eventStore;
    }

    public void execute(JoinGameCommand command, JoinGameRequest request) {
        Query decisionQuery = command.queryFor(request); // based on the Request
        List<StoredEvent> fetchResult = eventStore.fetch(decisionQuery);
        Result<Event, String> result = command.decide(request, fetchResult);
        if (result.isSuccess()) {
            eventStore.append(result.successValue());
        } else {
            throw new IllegalStateException("Command failed");
        }
    }

    public void execute(CreateGameCommand command, CreateGameRequest request) {
        Query decisionQuery = command.queryFor(request); // based on the Request
        List<StoredEvent> fetchResult = eventStore.fetch(decisionQuery);
        Result<Event, String> result = command.decide(request, fetchResult);
        if (result.isSuccess()) {
            eventStore.append(result.successValue());
        } else {
            throw new IllegalStateException("Command failed");
        }
    }
}
