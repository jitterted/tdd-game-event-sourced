package dev.ted.tddgame.application;

import dev.ted.tddgame.application.port.EventStore;
import dev.ted.tddgame.application.port.StoredEvent;
import dev.ted.tddgame.domain.GameCreated;
import dev.ted.tddgame.domain.GameHandle;
import dev.ted.tddgame.domain.MemberId;
import dev.ted.tddgame.domain.PlayerId;
import dev.ted.tddgame.domain.PlayerJoined;
import dev.ted.tddgame.jeslib.Event;
import dev.ted.tddgame.jeslib.Query;
import dev.ted.tddgame.jeslib.Result;

import java.util.List;

public class JoinGameCommand {

    // What's in a COMMAND:
    // ✅ 1. command request inputs = Join Game Request
    // 🔲 2. Query that fetches all events needed to derive decision state
    //       Some derived state may look like an "entity", e.g., is the Game full?
    //       Other derived state (outside of the "entity"), e.g., is this Member a Player in more than 2 games?
    //         a. QUERY to the event store supplied to the Command Executor
    //         b. Event Handling to build READ MODEL (derived state)
    // 🔲 3. (optional) fetch external info (I/O)
    // 🔲 4. decider: function that takes 1, 2, and 3 and emits an event (if invariants hold)
    //    also defines Append Condition
    // 🔲 5. undoer: function that emits an event that "reverses" a previous command

    private EventStore eventStore;

    public JoinGameCommand(EventStore eventStore) {
        this.eventStore = eventStore;
    }

    public JoinGameCommand() {
    }

    @Deprecated // use decide(Request, Context, etc.)
    public Result<Event, String> decide(JoinGameRequest joinGameRequest) {
        GameHandle gameHandle = joinGameRequest.gameHandle();
        List<Event> events = eventStore.fetch(JoinGameDecisionContext.queryFor(gameHandle))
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

    public Result<Event, String> decide(JoinGameRequest joinGameRequest, List<StoredEvent> fetchResult) {
        GameHandle gameHandle = joinGameRequest.gameHandle();
        List<Event> events = fetchResult.stream().map(StoredEvent::payload).toList();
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

    public Query queryFor(JoinGameRequest joinGameRequest) {
        return JoinGameDecisionContext.queryFor(joinGameRequest.gameHandle());
    }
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

    static Query queryFor(GameHandle gameHandle) {
        return Query.or(
                Query.of(GameCreated.class, gameHandle),
                Query.of(PlayerJoined.class, gameHandle)
        );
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