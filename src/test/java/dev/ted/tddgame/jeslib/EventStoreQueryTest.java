package dev.ted.tddgame.jeslib;

import dev.ted.tddgame.application.port.EventStore;
import dev.ted.tddgame.application.port.InMemoryEventStore;
import dev.ted.tddgame.application.port.StoredEvent;
import dev.ted.tddgame.domain.EventFactory;
import dev.ted.tddgame.domain.GameCreated;
import dev.ted.tddgame.domain.GameHandle;
import dev.ted.tddgame.domain.MemberId;
import dev.ted.tddgame.domain.MemberRegistered;
import dev.ted.tddgame.domain.PlayerJoined;
import dev.ted.tddgame.domain.Username;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Set;

import static dev.ted.tddgame.domain.EventFactory.gameCreated;
import static dev.ted.tddgame.domain.EventFactory.gameCreatedWithTitle;
import static dev.ted.tddgame.domain.EventFactory.memberRegistered;
import static dev.ted.tddgame.domain.EventFactory.playerJoined;
import static org.assertj.core.api.Assertions.*;

class EventStoreQueryTest {

    @Test
    void emptyQueryFetchesNoEvents() {
        EventStore eventStore = new InMemoryEventStore();
        eventStore.append(gameCreatedWithTitle("game"));
        eventStore.append(memberRegistered("blue"));

        assertThat(eventStore.fetch(Query.empty()))
                .as("Empty Query must not return any events.")
                .isEmpty();
    }

    @Test
    void returnsAllEventsMatchingSingleEventType() {
        EventStore eventStore = new InMemoryEventStore();
        eventStore.append(gameCreatedWithTitle("first"));
        eventStore.append(gameCreatedWithTitle("second"));
        eventStore.append(memberRegistered("blue"));

        List<StoredEvent> events = eventStore.fetch(
                Query.of(GameCreated.class));

        assertThat(events)
                .as("Expected two GameCreated events")
                .hasSize(2)
                .extracting(StoredEvent::payload)
                .hasOnlyElementsOfType(GameCreated.class);
    }

    @Test
    void returnsAllEventsMatchingMultipleEventTypes() {
        EventStore eventStore = new InMemoryEventStore();
        eventStore.append(gameCreatedWithTitle("first"));
        eventStore.append(gameCreatedWithTitle("second"));
        eventStore.append(playerJoined());
        eventStore.append(memberRegistered("blue"));

        List<StoredEvent> events = eventStore.fetch(
                Query.of(GameCreated.class, PlayerJoined.class));

        assertThat(events)
                .hasSize(3)
                .extracting(StoredEvent::payload)
                .hasOnlyElementsOfTypes(GameCreated.class, PlayerJoined.class);
    }

    @Test
    void queryReturnsEventsMatchingSingleEventTypeAndSingleTag() {
        EventStore eventStore = new InMemoryEventStore();
        eventStore.append(EventFactory.gameCreatedWithTitle("first"));
        eventStore.append(memberRegistered("my_username"));
        MemberRegistered blueMemberRegistered =
                memberRegistered("blue");
        eventStore.append(blueMemberRegistered);

        List<StoredEvent> events = eventStore.fetch(
                Query.of(MemberRegistered.class, new Username("blue"))
        );

        assertThat(events)
                .extracting(StoredEvent::payload)
                .containsExactly(blueMemberRegistered);
    }

    @Test
    void eventsMatchingMultipleTypesWithSingleTag() {
        EventStore eventStore = new InMemoryEventStore();
        String gameHandle = "single-game-handle";
        GameCreated gameCreated = gameCreated(gameHandle);
        eventStore.append(gameCreated);
        eventStore.append(gameCreated());
        eventStore.append(memberRegistered());
        PlayerJoined playerJoined = playerJoined(gameHandle);
        eventStore.append(playerJoined);

        GameHandle gameHandleTag = new GameHandle(gameHandle);
        List<StoredEvent> events = eventStore.fetch(
                Query.or(
                        Query.of(GameCreated.class, gameHandleTag),
                        Query.of(PlayerJoined.class, gameHandleTag)
                ));

        assertThat(events)
                .extracting(StoredEvent::payload)
                .containsExactlyInAnyOrder(gameCreated, playerJoined);
    }

    @Test
    void eventsMatchingSingleEventTypeAndMultipleTags() {
        EventStore eventStore = new InMemoryEventStore();
        String gameHandle = "game-handle-to-join";
        eventStore.append(gameCreated(gameHandle));
        PlayerJoined findThisPlayerJoined = playerJoined(gameHandle);
        eventStore.append(findThisPlayerJoined);
        PlayerJoined doNotFindThisPlayerJoined = playerJoined(gameHandle);
        eventStore.append(doNotFindThisPlayerJoined);

        Query query =
                Query.of(PlayerJoined.class,
                           Set.of(
                                   findThisPlayerJoined.gameHandle(),
                                   findThisPlayerJoined.memberId()));
        List<StoredEvent> events = eventStore.fetch(query);

        assertThat(events)
                .extracting(StoredEvent::payload)
                .containsExactly(findThisPlayerJoined);
    }

    @Test
    void eventsMatchingMultipleIndependentEventTypesAndMultipleTags() {
        EventStore eventStore = new InMemoryEventStore();
        eventStore.append(gameCreated("dont-want-game-handle"));
        GameHandle desiredGameHandle = new GameHandle("desired-game-handle");
        GameCreated desiredGameCreated = gameCreated(desiredGameHandle);
        eventStore.append(desiredGameCreated);
        eventStore.append(memberRegistered());
        MemberId desiredMemberId = MemberId.createRandom();
        MemberRegistered desiredMemberRegistered = memberRegistered(desiredMemberId);
        eventStore.append(desiredMemberRegistered);

        Query query = Query.or(
                Query.of(GameCreated.class, desiredGameHandle),
                Query.of(MemberRegistered.class, desiredMemberId));
        List<StoredEvent> events = eventStore.fetch(query);

        assertThat(events)
                .extracting(StoredEvent::payload)
                .containsExactlyInAnyOrder(desiredGameCreated,
                                           desiredMemberRegistered);
    }



}
