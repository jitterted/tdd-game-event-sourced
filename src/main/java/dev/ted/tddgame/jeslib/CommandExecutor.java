package dev.ted.tddgame.jeslib;

import dev.ted.tddgame.application.port.EventStore;
import dev.ted.tddgame.application.port.StoredEvent;

import java.util.List;

public class CommandExecutor {
    private final EventStore eventStore;

    public CommandExecutor(EventStore eventStore) {
        this.eventStore = eventStore;
    }

    public <REQUEST> void execute(Command<REQUEST> command, REQUEST request) {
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
