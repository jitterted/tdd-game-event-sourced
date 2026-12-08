package dev.ted.tddgame.application;

import dev.ted.tddgame.application.port.EventStore;
import dev.ted.tddgame.application.port.InMemoryEventStore;
import dev.ted.tddgame.domain.GameHandle;
import dev.ted.tddgame.domain.MemberId;
import dev.ted.tddgame.domain.PlayerId;
import dev.ted.tddgame.domain.PlayerJoined;
import dev.ted.tddgame.jeslib.Event;
import dev.ted.tddgame.jeslib.Result;

public class JoinGameCommand {

    // What's in a COMMAND:
    // 1. command request inputs = Join Game Request
    // 2. subject state READ MODEL ("entity"-like) = Game entity
    //    a. QUERY to the event store
    //    b. Event Handling to build READ MODEL
    // 3. (optional) other derived state (READ MODEL) = Player details
    //    a. QUERY to the event store
    //    b. Event Handling to build READ MODEL
    // 4. (optional) fetch external info (I/O)
    // 5. decider: function that takes 1-4 and emits event
    //    also defines Append Condition
    // 6. undoer: function that emits an event that "reverses" a previous command

    private final EventStore eventStore;

    public JoinGameCommand(EventStore eventStore) {
        this.eventStore = eventStore;
    }

    public static JoinGameCommand createForTest() {
        return new JoinGameCommand(new InMemoryEventStore());
    }

    public Result<Event, String> execute(MemberId memberId, GameHandle gameHandle) {
        return Result.success(
                new PlayerJoined(memberId, PlayerId.createRandom(), gameHandle));
    }

}
