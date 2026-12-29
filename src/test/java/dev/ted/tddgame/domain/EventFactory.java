package dev.ted.tddgame.domain;

import dev.ted.tddgame.application.port.EventStore;
import dev.ted.tddgame.application.port.InMemoryEventStore;
import dev.ted.tddgame.application.port.StoredEvent;
import dev.ted.tddgame.jeslib.Event;
import org.jspecify.annotations.NullMarked;

import java.time.Instant;
import java.util.Arrays;
import java.util.List;
import java.util.Set;
import java.util.UUID;

@NullMarked
public class EventFactory {
    public static GameCreated gameCreated() {
        return gameCreatedWithTitle("title");
    }

    public static GameCreated gameCreatedWithTitle(String title) {
        return new GameCreated(new GameHandle("gameHandle"),
                               title,
                               "irrelevant-creator");
    }

    public static GameCreated gameCreated(String gameHandle) {
        return gameCreated(new GameHandle(gameHandle));
    }

    public static GameCreated gameCreated(GameHandle gameHandle) {
        return new GameCreated(gameHandle,
                               "irrelevant-title",
                               "irrelevant-creator");
    }

    public static StoredEvent toStoredEvent(Event event) {
        return new StoredEvent(1L,
                               event.getClass(),
                               UUID.randomUUID(),
                               Instant.now(),
                               Set.of(), event,
                               null);
    }

    public static MemberRegistered memberRegistered(String username) {
        return new MemberRegistered(
                new Username(username),
                MemberId.createRandom());
    }

    public static MemberRegistered memberRegistered() {
        return memberRegistered("irrelevant-username");
    }

    public static MemberRegistered memberRegistered(MemberId memberId) {
        return new MemberRegistered(new Username("irrelevant-username"),
                                    memberId);
    }

    public static PlayerJoined playerJoined(GameHandle gameHandle, MemberId memberId) {
        return new PlayerJoined(memberId, PlayerId.createRandom(), gameHandle);
    }

    public static EventStore givenEvents(Event... events) {
        return givenEvents(Arrays.asList(events));
    }

    public static EventStore givenEvents(List<Event> eventList) {
        EventStore eventStore = new InMemoryEventStore();
        for (Event event : eventList) {
            eventStore.append(event);
        }
        return eventStore;
    }

    public static List<Event> gameCreatedFourMembersJoin(GameHandle gameHandle) {
        MemberId memberId1 = MemberId.createRandom();
        MemberId memberId2 = MemberId.createRandom();
        MemberId memberId3 = MemberId.createRandom();
        MemberId memberId4 = MemberId.createRandom();
        return List.of(gameCreated(gameHandle),
                       memberRegistered(memberId1),
                       memberRegistered(memberId2),
                       memberRegistered(memberId3),
                       memberRegistered(memberId4),
                       playerJoined(gameHandle, memberId1),
                       playerJoined(gameHandle, memberId2),
                       playerJoined(gameHandle, memberId3),
                       playerJoined(gameHandle, memberId4));
    }

    @NullMarked
    public static PlayerJoined playerJoined() {
        return playerJoined("irrelevant-game-handle");
    }

    @NullMarked
    public static PlayerJoined playerJoined(String gameHandle) {
        return new PlayerJoined(MemberId.createRandom(),
                                PlayerId.createRandom(),
                                new GameHandle(gameHandle));
    }
}
