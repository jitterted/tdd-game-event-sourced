package dev.ted.tddgame.application;

import dev.ted.tddgame.application.port.EventStore;
import dev.ted.tddgame.application.port.QueryPredicate;
import dev.ted.tddgame.application.port.StoredEvent;
import dev.ted.tddgame.domain.GameCreated;
import dev.ted.tddgame.domain.GameHandle;
import dev.ted.tddgame.domain.MemberId;
import dev.ted.tddgame.domain.PlayerId;
import dev.ted.tddgame.domain.PlayerJoined;
import dev.ted.tddgame.jeslib.Event;
import dev.ted.tddgame.jeslib.Result;

import java.util.List;
import java.util.Set;

public class JoinGameCommand {

    // What's in a COMMAND:
    // ✅ 1. command request inputs = Join Game Request
    // [] 2. subject state READ MODEL ("entity"-like) = Game entity
    //      a. QUERY to the event store
    //      b. Event Handling to build READ MODEL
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

    public Result<Event, String> execute(JoinGameRequest joinGameRequest) {
        GameHandle gameHandle = joinGameRequest.gameHandle();
        List<Event> events = eventStore.query(JoinGameDecisionContext.queryFor(gameHandle))
                                       .stream().map(StoredEvent::payload).toList();
        JoinGameDecisionContext decisionContext = new JoinGameDecisionContext(events);

        if (decisionContext.isGameFull()) {
            return Result.failure("Game '" + gameHandle.gameHandle() + "' is full.");
        }

        MemberId memberId = joinGameRequest.memberId();
        if (decisionContext.memberAlreadyInGame(memberId)) {
            return Result.failure("Member '" + memberId.uuid() + "' is already in game '" + gameHandle.gameHandle());
        }

        return Result.success(
                new PlayerJoined(memberId,
                                 PlayerId.createRandom(),
                                 gameHandle));
    }

    record JoinGameRequest(MemberId memberId, GameHandle gameHandle) {}
}

@SuppressWarnings("ClassCanBeRecord") // because if it's a record, it will have a constructor that takes a boolean for gameFull, which we do not want
class JoinGameDecisionContext {

    private final boolean gameFull;
    private final List<Event> events;

    public JoinGameDecisionContext(List<Event> events) {
        if (events.isEmpty()) {
            throw new IllegalArgumentException("1 or more events are required");
        }
        this.events = events;
        gameFull = events.size() >= 5;
    }

    static QueryPredicate queryFor(GameHandle gameHandle) {
        return new QueryPredicate(
                Set.of(GameCreated.class, PlayerJoined.class),
                gameHandle);
    }

    public boolean isGameFull() {
        return gameFull;
    }

    public boolean memberAlreadyInGame(MemberId memberId) {
        return events.stream().anyMatch(event -> {
            if (event instanceof PlayerJoined playerJoined) {
                return playerJoined.memberId().equals(memberId);
            }
            return false;
        });
    }
}