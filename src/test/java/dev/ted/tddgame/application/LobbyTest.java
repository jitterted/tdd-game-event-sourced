package dev.ted.tddgame.application;

import dev.ted.tddgame.application.port.EventStore;
import dev.ted.tddgame.application.port.InMemoryEventStore;
import dev.ted.tddgame.application.port.StoredEvent;
import dev.ted.tddgame.domain.GameCreated;
import dev.ted.tddgame.domain.GameHandle;
import dev.ted.tddgame.jeslib.CommandExecutor;
import dev.ted.tddgame.jeslib.Query;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.*;

class LobbyTest {

    @Nested
    class CommandGeneratesEvent {

        @Test
        void createGame_GameCreated() {
            CreateGameCommand createGameCommand = new CreateGameCommand();
            GameHandle gameHandle = new GameHandle("game-handle");
            CreateGameRequest createGameRequest =
                    new CreateGameRequest("Creator", gameHandle, "Title of Game");
            EventStore eventStore = new InMemoryEventStore();
            CommandExecutor commandExecutor = new CommandExecutor(eventStore);

            commandExecutor.execute(createGameCommand, createGameRequest);

            assertThat(eventStore.fetch(Query.of(GameCreated.class, gameHandle)))
                    .extracting(StoredEvent::payload)
                    .containsExactly(
                            new GameCreated(gameHandle, "Title of Game", "Creator"));
        }
    }


}
