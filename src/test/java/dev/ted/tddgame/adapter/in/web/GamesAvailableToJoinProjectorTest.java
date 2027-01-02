package dev.ted.tddgame.adapter.in.web;

import dev.ted.tddgame.application.port.EventStore;
import dev.ted.tddgame.application.port.InMemoryEventStore;
import dev.ted.tddgame.domain.EventFactory;
import dev.ted.tddgame.domain.GameCreated;
import dev.ted.tddgame.domain.GameHandle;
import dev.ted.tddgame.domain.MemberId;
import dev.ted.tddgame.domain.MemberRegistered;
import dev.ted.tddgame.domain.Username;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.assertj.core.api.Assertions.*;

class GamesAvailableToJoinProjectorTest {

    @Test
    void gameCreated_AddsGame_GamesAvailableToJoin() {
        EventStore eventStore = new InMemoryEventStore();
        GamesAvailableToJoinProjector projector = new GamesAvailableToJoinProjector();
        eventStore.subscribe(projector);
        eventStore.append(new GameCreated(
                new GameHandle("sun-dog-20"), "Title of Game", "Creator"));

        GamesAvailableToJoin expected = new GamesAvailableToJoin();
        expected.add(new GamesAvailableToJoin.AvailableGame(
                "sun-dog-20",
                "Title of Game", List.of()));
        assertThat(projector.projection())
                .isEqualTo(expected);
    }

    @Test
    void availableGamesTracksPlayersThatJoined() {
        EventStore eventStore = new InMemoryEventStore();
        GamesAvailableToJoinProjector projector = new GamesAvailableToJoinProjector();
        eventStore.subscribe(projector);
        GameHandle gameHandle = new GameHandle("joined-game");
        eventStore.append(new GameCreated(gameHandle,
                                          "The Game Title",
                                          "irrelevant-creator"));
        MemberId memberId = MemberId.createRandom();
        eventStore.append(new MemberRegistered(new Username("Player1"), memberId));

        eventStore.append(EventFactory.playerJoined(gameHandle, memberId));

        GamesAvailableToJoin.AvailableGame firstAvailableGame = projector.projection().games().getFirst();
        assertThat(firstAvailableGame.title())
                .isEqualTo("The Game Title");
        assertThat(firstAvailableGame.players())
                .first()
                .isEqualTo("Player1");
    }

}