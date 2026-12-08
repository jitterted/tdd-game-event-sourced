package dev.ted.tddgame.application;

import dev.ted.tddgame.application.port.EventStore;
import dev.ted.tddgame.application.port.InMemoryEventStore;
import dev.ted.tddgame.domain.GameHandle;
import dev.ted.tddgame.domain.MemberId;
import dev.ted.tddgame.domain.PlayerJoined;
import dev.ted.tddgame.jeslib.Event;
import dev.ted.tddgame.jeslib.Result;
import org.assertj.core.api.Assertions;
import org.jspecify.annotations.NonNull;
import org.junit.jupiter.api.Test;

import java.util.Set;

import static dev.ted.tddgame.domain.EventFactory.gameCreated;
import static dev.ted.tddgame.domain.EventFactory.memberRegistered;
import static dev.ted.tddgame.domain.EventFactory.playerJoined;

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
                joinGameCommand.execute(memberId, gameHandle);

        Assertions.assertThat(Set.of(gameHandle))
                  .extracting(GameHandle::gameHandle)
                  .isNotNull();

        EventResultAssert.assertThat(result)
                         .succeeded()
                         .isOfType(PlayerJoined.class)
                         .containsTagValues(gameHandle, memberId)
                         .hasNonNullValuesFor(PlayerJoined::playerId);
    }

    @Test
    void joinFullGameReturnsFailureWithNoEventGenerated() {
        GameHandle gameHandle = new GameHandle("game that is full");
        MemberId memberId1 = MemberId.createRandom();
        MemberId memberId2 = MemberId.createRandom();
        MemberId memberId3 = MemberId.createRandom();
        MemberId memberId4 = MemberId.createRandom();
        EventStore eventStore = givenEvents(
                gameCreated(gameHandle),
                memberRegistered(memberId1),
                memberRegistered(memberId2),
                memberRegistered(memberId3),
                memberRegistered(memberId4),
                playerJoined(gameHandle, memberId1),
                playerJoined(gameHandle, memberId2),
                playerJoined(gameHandle, memberId3),
                playerJoined(gameHandle, memberId4)
        );

        JoinGameCommand joinGameCommand = new JoinGameCommand(eventStore);

        Result<Event, String> result =
                joinGameCommand.execute(MemberId.createRandom(), gameHandle);

        EventResultAssert.assertThat(result)
                .failed();
    }

    private static @NonNull EventStore givenEvents(Event... events) {
        EventStore eventStore = new InMemoryEventStore();
        for (Event event : events) {
            eventStore.append(event);
        }
        return eventStore;
    }
}