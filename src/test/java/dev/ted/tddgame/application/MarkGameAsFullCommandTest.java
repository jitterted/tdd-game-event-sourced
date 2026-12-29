package dev.ted.tddgame.application;

import dev.ted.tddgame.application.port.EventStore;
import dev.ted.tddgame.domain.EventFactory;
import dev.ted.tddgame.domain.GameHandle;
import dev.ted.tddgame.domain.GameIsFull;
import dev.ted.tddgame.domain.MemberId;
import dev.ted.tddgame.jeslib.Event;
import dev.ted.tddgame.jeslib.Result;
import org.junit.jupiter.api.Test;

class MarkGameAsFullCommandTest {

    @Test
    void markGameAsFullForFullGameEmitsGameIsFull() {
        GameHandle gameHandle = new GameHandle("svg123");
        EventStore eventStore = EventFactory.givenEvents(
                EventFactory.gameCreatedFourMembersJoin(gameHandle));
        MarkGameAsFullCommand command = new MarkGameAsFullCommand(eventStore);

        Result<Event, String> result =
                command.execute(
                        new MarkGameAsFullCommand.MarkGameAsFullRequest(gameHandle));

        EventResultAssert.assertThat(result)
                         .succeeded()
                         .event()
                         .isEqualTo(new GameIsFull(gameHandle));
    }

    @Test
    void markGameAsFullFailsIfGameIsNotCurrentlyFull() {
        GameHandle gameHandle = new GameHandle("zip987");
        EventStore eventStore = EventFactory.givenEvents(
                EventFactory.gameCreated(gameHandle),
                EventFactory.playerJoined(gameHandle, MemberId.createRandom()),
                EventFactory.playerJoined(gameHandle, MemberId.createRandom()),
                EventFactory.playerJoined(gameHandle, MemberId.createRandom()));
        MarkGameAsFullCommand command = new MarkGameAsFullCommand(eventStore);

        Result<Event, String> result =
                command.execute(
                        new MarkGameAsFullCommand.MarkGameAsFullRequest(gameHandle));

        EventResultAssert.assertThat(result)
                         .failed()
                         .isEqualTo("Game 'zip987' is not currently full: has fewer than 4 players.");
    }
}