package dev.ted.tddgame.application;

import dev.ted.tddgame.application.port.EventStore;
import dev.ted.tddgame.application.port.StoredEvent;
import dev.ted.tddgame.domain.EventFactory;
import dev.ted.tddgame.domain.GameHandle;
import dev.ted.tddgame.domain.GameIsFull;
import dev.ted.tddgame.domain.MemberId;
import dev.ted.tddgame.jeslib.CommandExecutor;
import dev.ted.tddgame.jeslib.Query;
import dev.ted.tddgame.jeslib.Result;
import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.*;

class MarkGameAsFullCommandTest {

    @Test
    void markGameAsFullForFullGameEmitsGameIsFull() {
        GameHandle gameHandle = new GameHandle("svg123");
        EventStore eventStore = EventFactory.givenEvents(
                EventFactory.gameCreatedFourMembersJoin(gameHandle));
        CommandExecutor commandExecutor = new CommandExecutor(eventStore);

        commandExecutor.dispatch(new MarkGameAsFullRequest(gameHandle));

        assertThat(eventStore.fetch(Query.of(GameIsFull.class)))
                .extracting(StoredEvent::payload)
                .containsExactly(new GameIsFull(gameHandle));
    }

    @Test
    @Disabled
    void markGameAsFullFailsIfGameIsNotCurrentlyFull() {
        GameHandle gameHandle = new GameHandle("zip987");
        EventStore eventStore = EventFactory.givenEvents(
                EventFactory.gameCreated(gameHandle),
                EventFactory.playerJoined(gameHandle, MemberId.createRandom()),
                EventFactory.playerJoined(gameHandle, MemberId.createRandom()),
                EventFactory.playerJoined(gameHandle, MemberId.createRandom()));
        CommandExecutor commandExecutor = new CommandExecutor(eventStore);

        Result<StoredEvent, String> result =
            commandExecutor.dispatch(new MarkGameAsFullRequest(gameHandle));

        assertThat(result.isFailure())
                .isTrue();
//        EventResultAssert.assertThat(result)
//                         .failed()
//                         .isEqualTo("Game 'zip987' is not currently full: has fewer than 4 players.");
        assertThat(eventStore.fetch(Query.of(GameIsFull.class)))
                .as("No GameIsFull events should have been appended as the game is not yet full.")
                .isEmpty();
    }
}