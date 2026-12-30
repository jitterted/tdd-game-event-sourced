package dev.ted.tddgame.jeslib;

import dev.ted.tddgame.application.CreateGameRequest;
import dev.ted.tddgame.application.JoinGameCommand;
import dev.ted.tddgame.application.JoinGameRequest;
import dev.ted.tddgame.application.port.EventStore;
import dev.ted.tddgame.application.port.InMemoryEventStore;
import dev.ted.tddgame.application.port.StoredEvent;
import dev.ted.tddgame.domain.EventFactory;
import dev.ted.tddgame.domain.GameCreated;
import dev.ted.tddgame.domain.GameHandle;
import dev.ted.tddgame.domain.MemberId;
import dev.ted.tddgame.domain.PlayerJoined;
import org.junit.jupiter.api.Test;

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

        new CommandExecutor(eventStore).execute(command, joinGameRequest);

        assertThat(eventStore.fetch(command.queryFor(joinGameRequest)))
                .hasSize(2)
                .extracting(StoredEvent::payload)
                .hasExactlyElementsOfTypes(
                        GameCreated.class,
                        PlayerJoined.class);
    }

    @Test
    void dispatchCommand() {
        EventStore eventStore = new InMemoryEventStore();
        CommandExecutor commandExecutor = new CommandExecutor(eventStore);
        CreateGameRequest createGameRequest = new CreateGameRequest("Creator", new GameHandle("the-game"), "Title of Game");

        commandExecutor.dispatch(createGameRequest);

        assertThat(eventStore.fetch(Query.of(GameCreated.class)))
                .as("Should have appended 1 GameCreated event")
                .hasSize(1)
                .extracting(StoredEvent::payload)
                .hasExactlyElementsOfTypes(GameCreated.class);
    }

    @Test
    void unknownDispatchRequestTypeThrowsException() {
        EventStore eventStore = new InMemoryEventStore();
        CommandExecutor commandExecutor = new CommandExecutor(eventStore);

        assertThatIllegalArgumentException()
                .isThrownBy(() -> commandExecutor.dispatch(new UnknownRequest()));
    }

    record UnknownRequest() {}
}

