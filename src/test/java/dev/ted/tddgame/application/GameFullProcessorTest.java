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

import java.util.List;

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

        List<StoredEvent> events = eventStore.fetch(
                Query.of(GameIsFull.class));

        assertThat(events)
                .extracting(StoredEvent::payload)
                .containsExactly(new GameIsFull(gameHandle));
    }

}