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

import java.util.List;

import static dev.ted.tddgame.domain.EventFactory.gameCreated;
import static dev.ted.tddgame.domain.EventFactory.memberRegistered;
import static org.assertj.core.api.Assertions.*;

public class CommandExecutorTest {

    @Test
    void executeCommandThatSucceedsReturnsSuccessResultWithStoredEvent() {
        GameHandle gameHandle = new GameHandle("some-game-handle");
        MemberId memberId = MemberId.createRandom();
        EventStore eventStore = EventFactory.givenEvents(
                gameCreated(gameHandle),
                memberRegistered(memberId)
        );
        JoinGameCommand command = new JoinGameCommand();
        JoinGameRequest joinGameRequest = new JoinGameRequest(memberId, gameHandle);
        CommandExecutor commandExecutor = new CommandExecutor(eventStore);

        Result<StoredEvent, String> result =
                commandExecutor.execute(command, joinGameRequest);

        assertThat(result.isSuccess())
                .isTrue();

        assertThat(eventStore.fetch(command.queryFor(joinGameRequest)))
                .hasSize(2)
                .extracting(StoredEvent::payload)
                .hasExactlyElementsOfTypes(
                        GameCreated.class,
                        PlayerJoined.class);
    }

    @Test
    void executeCommandThatFailsReturnsFailureResult() {
        AlwaysFailsRequest request = new AlwaysFailsRequest();
        CommandExecutor commandExecutor = CommandExecutor.createForTest();

        Result<StoredEvent, String> result =
                commandExecutor.execute(new AlwaysFailsCommand(), request);

        assertThat(result.isFailure())
                .isTrue();
        assertThat(result.failureInfo())
                .isEqualTo("This Command Always Fails");
    }

    static class AlwaysFailsCommand implements Command<AlwaysFailsRequest> {

        @Override
        public Result<Event, String> decide(AlwaysFailsRequest alwaysFailsRequest, List<StoredEvent> fetchResult) {
            return Result.failure("This Command Always Fails");
        }

        @Override
        public Query queryFor(AlwaysFailsRequest alwaysFailsRequest) {
            return Query.empty();
        }
    }

    record AlwaysFailsRequest() {}

    @Test
    void dispatchCommandSucceedsWhenCommandSucceeds() {
        EventStore eventStore = new InMemoryEventStore();
        CommandExecutor commandExecutor = new CommandExecutor(eventStore);
        CreateGameRequest createGameRequest = new CreateGameRequest("Creator", new GameHandle("the-game"), "Title of Game");

        Result<StoredEvent, String> result = commandExecutor.dispatch(createGameRequest);

        assertThat(result.isSuccess())
                .as("Command succeeded, so Result should be Success")
                .isTrue();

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

