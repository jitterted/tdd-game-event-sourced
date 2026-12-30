package dev.ted.tddgame.jeslib;

import dev.ted.tddgame.application.EventResultAssert;
import dev.ted.tddgame.application.JoinGameCommand;
import dev.ted.tddgame.application.JoinGameRequest;
import dev.ted.tddgame.application.port.EventStore;
import dev.ted.tddgame.application.port.StoredEvent;
import dev.ted.tddgame.domain.EventFactory;
import dev.ted.tddgame.domain.GameCreated;
import dev.ted.tddgame.domain.GameHandle;
import dev.ted.tddgame.domain.MemberId;
import dev.ted.tddgame.domain.PlayerJoined;
import org.junit.jupiter.api.Test;

import java.util.List;

import static dev.ted.tddgame.domain.EventFactory.gameCreated;
import static dev.ted.tddgame.domain.EventFactory.memberRegistered;
import static org.assertj.core.api.Assertions.*;

public class CommandExecutorTest {

    @Test
    void executeCommand() {
        GameHandle gameHandle = new GameHandle("some-game-handle");
        MemberId memberId = MemberId.createRandom();
        EventStore eventStore = EventFactory.givenEvents(
                gameCreated(gameHandle),
                memberRegistered(memberId)
        );
        JoinGameCommand command = new JoinGameCommand();
        JoinGameRequest joinGameRequest = new JoinGameRequest(memberId, gameHandle);
        Query decisionQuery = command.queryFor(joinGameRequest); // based on the Request

        assertThat(eventStore.fetch(decisionQuery))
                .hasSize(1)
                .extracting(StoredEvent::payload)
                .hasExactlyElementsOfTypes(GameCreated.class);

        List<StoredEvent> fetchResult = eventStore.fetch(decisionQuery);
        Result<Event, String> result = command.decide(
                joinGameRequest, fetchResult);

        EventResultAssert.assertThat(result)
                         .succeeded()
                         .isOfType(PlayerJoined.class);

        if (result.isSuccess()) {
            eventStore.append(result.successValue());
        } else {
            fail("Command should not have failed.");
        }

        assertThat(eventStore.fetch(decisionQuery))
                .hasSize(2)
                .extracting(StoredEvent::payload)
                .hasExactlyElementsOfTypes(
                        GameCreated.class,
                        PlayerJoined.class);
    }
}
