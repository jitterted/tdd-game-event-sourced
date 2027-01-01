package dev.ted.tddgame.application;

import dev.ted.tddgame.application.port.EventStore;
import dev.ted.tddgame.application.port.InMemoryEventStore;
import dev.ted.tddgame.application.port.StoredEvent;
import dev.ted.tddgame.domain.GameHandle;
import dev.ted.tddgame.domain.GameIsFull;
import dev.ted.tddgame.domain.MemberId;
import dev.ted.tddgame.jeslib.CommandExecutor;
import dev.ted.tddgame.jeslib.Query;
import org.junit.jupiter.api.Test;

import static dev.ted.tddgame.domain.EventFactory.gameCreated;
import static dev.ted.tddgame.domain.EventFactory.playerJoined;
import static org.assertj.core.api.Assertions.*;

class GameFullProcessorTest {

    /*
    GIVEN
        GameCreated(leaf20)
        PlayerJoined(m1, pl1, leaf20)
        PlayerJoined(m3, pl2, leaf20)
        PlayerJoined(m5, pl3, leaf20)
    WHEN
        PlayerJoined(m7, pl4, leaf20)
    THEN
        Execute MarkGameAsFull(leaf20)
            EMITS
        GameIsFull(leaf20)
    */

    @Test
    void gameIsFullEmittedWhenFourPlayersJoinCreatedGame() {
        GameHandle gameHandle = new GameHandle("leaf20");
        EventStore eventStore = new InMemoryEventStore();
        CommandExecutor commandExecutor = new CommandExecutor(eventStore);
        GameFullProcessor gameFullProcessor = new GameFullProcessor(commandExecutor);
        eventStore.subscribe(gameFullProcessor);
        eventStore.append(gameCreated(gameHandle));
        eventStore.append(playerJoined(gameHandle, MemberId.createRandom()));
        eventStore.append(playerJoined(gameHandle, MemberId.createRandom()));
        eventStore.append(playerJoined(gameHandle, MemberId.createRandom()));

        eventStore.append(playerJoined(gameHandle, MemberId.createRandom()));

        assertThat(eventStore.fetch(Query.of(GameIsFull.class)))
                .extracting(StoredEvent::payload)
                .containsExactly(new GameIsFull(gameHandle));
    }

    @Test
    void gameIsFullEventsEmittedWhenPlayersJoinDifferentGamesOneBecomesFull() {
        EventStore eventStore = new InMemoryEventStore();
        CommandExecutor commandExecutor = new CommandExecutor(eventStore);
        GameFullProcessor gameFullProcessor = new GameFullProcessor(commandExecutor);
        eventStore.subscribe(gameFullProcessor);
        GameHandle gameHandle1 = new GameHandle("game 1");
        GameHandle gameHandle2 = new GameHandle("game 2");
        eventStore.append(gameCreated(gameHandle2));
        eventStore.append(playerJoined(gameHandle2, MemberId.createRandom()));
        eventStore.append(playerJoined(gameHandle2, MemberId.createRandom()));
        eventStore.append(playerJoined(gameHandle2, MemberId.createRandom()));
        eventStore.append(gameCreated(gameHandle1));
        eventStore.append(playerJoined(gameHandle2, MemberId.createRandom()));

        assertThat(eventStore.fetch(Query.of(GameIsFull.class)))
                .extracting(StoredEvent::payload)
                .as("Game 2 is full, so event should have been appended for it.")
                .containsExactly(new GameIsFull(gameHandle2));
    }

}