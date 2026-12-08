package dev.ted.tddgame.application;

import dev.ted.tddgame.application.port.EventStore;
import dev.ted.tddgame.application.port.InMemoryEventStore;
import dev.ted.tddgame.domain.GameHandle;
import dev.ted.tddgame.domain.MemberId;
import dev.ted.tddgame.domain.PlayerJoined;
import dev.ted.tddgame.jeslib.Event;
import dev.ted.tddgame.jeslib.Result;
import org.jspecify.annotations.NonNull;
import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import java.util.Arrays;
import java.util.List;
import java.util.Set;

import static dev.ted.tddgame.domain.EventFactory.gameCreated;
import static dev.ted.tddgame.domain.EventFactory.memberRegistered;
import static dev.ted.tddgame.domain.EventFactory.playerJoined;
import static java.util.Collections.emptyList;
import static org.assertj.core.api.Assertions.*;

class JoinGameCommandTest {

    @Test
    void executeJoinGameForEmptyGameReturnsSuccessfulPlayerJoinedEvent() {
        GameHandle gameHandle = new GameHandle("game to be joined");
        MemberId memberId = MemberId.createRandom();
        EventStore eventStore = givenEvents(
                gameCreated(gameHandle),
                memberRegistered(memberId));
        JoinGameCommand joinGameCommand = new JoinGameCommand(eventStore);

        Result<Event, String> result =
                joinGameCommand.execute(new JoinGameCommand.JoinGameRequest(memberId, gameHandle));

        assertThat(Set.of(gameHandle))
                  .extracting(GameHandle::gameHandle)
                  .isNotNull();

        EventResultAssert.assertThat(result)
                         .succeeded()
                         .isOfType(PlayerJoined.class)
                         .containsTagValues(gameHandle, memberId)
                         .hasNonNullValuesFor(PlayerJoined::playerId);
    }

    @Test
    @Disabled // until decision context is complete
    void joinFullGameReturnsFailureWithNoEventGenerated() {
        GameHandle gameHandle = new GameHandle("game that is full");
        List<Event> events = gameCreatedFourMembersJoin(gameHandle);
        EventStore eventStore = givenEvents(events);

        JoinGameCommand joinGameCommand = new JoinGameCommand(eventStore);

        Result<Event, String> result =
                joinGameCommand.execute(
                        new JoinGameCommand.JoinGameRequest(
                                MemberId.createRandom(), gameHandle));

        EventResultAssert.assertThat(result)
                .failed();
    }

    private static @NonNull List<Event> gameCreatedFourMembersJoin(GameHandle gameHandle) {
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

    private static @NonNull EventStore givenEvents(Event... events) {
        return givenEvents(Arrays.asList(events));
    }

    private static @NonNull EventStore givenEvents(List<Event> eventList) {
        EventStore eventStore = new InMemoryEventStore();
        for (Event event : eventList) {
            eventStore.append(event);
        }
        return eventStore;
    }

    @Nested
    class DecisionContext {
        @Test
        void emptyEventListThrowsException() {
            assertThatIllegalArgumentException()
                    .isThrownBy(() -> new JoinGameDecisionContext(emptyList()))
                    .withMessage("1 or more events are required");
        }

        @Test
        void gameCreatedEventProjectsToGameNotFull() {
            JoinGameDecisionContext decisionContext =
                    new JoinGameDecisionContext(List.of(gameCreated()));

            assertThat(decisionContext.isGameFull())
                    .as("Only GameCreated, so game should NOT be Full")
                    .isFalse();
        }

        @Test
        void fourPlayerJoinedEventsProjectsToGameFull() {
            GameHandle gameHandle = new GameHandle("game that is full");
            JoinGameDecisionContext decisionContext =
                    new JoinGameDecisionContext(
                            List.of(gameCreated(gameHandle),
                                    playerJoined(gameHandle, MemberId.createRandom()),
                                    playerJoined(gameHandle, MemberId.createRandom()),
                                    playerJoined(gameHandle, MemberId.createRandom()),
                                    playerJoined(gameHandle, MemberId.createRandom())));

            assertThat(decisionContext.isGameFull())
                    .as("After 4 players joined, the game should be Full")
                    .isTrue();
        }

        @Test
        void threePlayerJoinedEventsProjectsToGameNotFull() {
            GameHandle gameHandle = new GameHandle("game that is not full");
            List<Event> events = List.of(gameCreated(gameHandle),
                           playerJoined(gameHandle, MemberId.createRandom()),
                           playerJoined(gameHandle, MemberId.createRandom()),
                           playerJoined(gameHandle, MemberId.createRandom()));
            JoinGameDecisionContext decisionContext =
                    new JoinGameDecisionContext(events);

            assertThat(decisionContext.isGameFull())
                    .as("After only 3 players joined, the game should NOT be Full")
                    .isFalse();

        }
    }
}