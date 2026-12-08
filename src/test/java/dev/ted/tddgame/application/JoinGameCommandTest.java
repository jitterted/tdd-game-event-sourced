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
                         .containsValueForTagNamed("player");
    }

    @Test
    void joinFullGameReturnsFailureWithNoEventGenerated() {
//        GameHandle gameHandle = new GameHandle("game that is full");
//        givenEvents(
//                gameCreated(gameHandle),
//                memberRegistered(), memberRegistered(), memberRegistered(), memberRegistered(),
//                );
    }

    private static @NonNull EventStore givenEvents(Event gameCreated, Event memberRegistered) {
        EventStore eventStore = new InMemoryEventStore();
        eventStore.append(gameCreated);
        eventStore.append(memberRegistered);
        return eventStore;
    }
}