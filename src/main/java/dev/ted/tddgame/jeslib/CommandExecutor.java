package dev.ted.tddgame.jeslib;

import dev.ted.tddgame.application.CreateGameCommand;
import dev.ted.tddgame.application.CreateGameRequest;
import dev.ted.tddgame.application.MarkGameAsFullCommand;
import dev.ted.tddgame.application.MarkGameAsFullRequest;
import dev.ted.tddgame.application.port.EventStore;
import dev.ted.tddgame.application.port.InMemoryEventStore;
import dev.ted.tddgame.application.port.StoredEvent;

import java.util.List;

public class CommandExecutor {
    private final EventStore eventStore;

    public CommandExecutor(EventStore eventStore) {
        this.eventStore = eventStore;
    }

    static CommandExecutor createForTest() {
        return new CommandExecutor(new InMemoryEventStore());
    }

    <REQUEST> Result<Event, String> execute(Command<REQUEST> command, REQUEST request) {
        Query decisionQuery = command.queryFor(request); // based on the Request
        List<StoredEvent> fetchResult = eventStore.fetch(decisionQuery);
        Result<Event, String> result = command.decide(request, fetchResult);
        if (result.isSuccess()) {
            eventStore.append(result.successValue());
        }
        return result;
    }

    public <REQUEST> void dispatch(REQUEST request) {
        switch (request) {
            case CreateGameRequest cgr -> execute(new CreateGameCommand(), cgr);
            case MarkGameAsFullRequest markGameAsFullRequest
                -> execute(new MarkGameAsFullCommand(), markGameAsFullRequest);
            case null, default -> throw new IllegalArgumentException();
        }
    }
}
