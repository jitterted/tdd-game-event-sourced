package dev.ted.tddgame.application;

import dev.ted.tddgame.application.port.EventStore;
import dev.ted.tddgame.application.port.StoredEvent;
import dev.ted.tddgame.domain.EventFactory;
import dev.ted.tddgame.domain.GameHandle;
import dev.ted.tddgame.domain.MemberId;
import dev.ted.tddgame.domain.PlayerJoined;
import dev.ted.tddgame.jeslib.Event;
import dev.ted.tddgame.jeslib.Query;
import dev.ted.tddgame.jeslib.Result;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import java.util.List;

import static dev.ted.tddgame.domain.EventFactory.gameCreated;
import static dev.ted.tddgame.domain.EventFactory.memberRegistered;
import static dev.ted.tddgame.domain.EventFactory.playerJoined;
import static java.util.Collections.emptyList;
import static org.assertj.core.api.Assertions.*;

class JoinGameCommandTest {

    @Test
    void executeJoinGameForEmptyGameReturnsSuccessfulPlayerJoinedEvent() {
        GameHandle gameHandle = new GameHandle("game to be joined");
        MemberId memberId = MemberId.createRandom();
        EventStore eventStore = EventFactory.givenEvents(
                gameCreated(gameHandle),
                memberRegistered(memberId));
        JoinGameCommand joinGameCommand = new JoinGameCommand();

        JoinGameRequest request = new JoinGameRequest(memberId, gameHandle);
        Result<Event, String> result = joinGameCommand.decide(
                request, eventStore.fetch(joinGameCommand.queryFor(request)));

        EventResultAssert.assertThat(result)
                         .succeeded()
                         .isOfType(PlayerJoined.class)
                         .containsTagValues(gameHandle, memberId)
                         .hasNonNullValuesFor(PlayerJoined::playerId);
    }

    @Test
    void joinFullGameReturnsFailureWithNoEventGenerated() {
        GameHandle gameHandle = new GameHandle("game that is full");
        List<Event> events = EventFactory.gameCreatedFourMembersJoin(gameHandle);
        EventStore eventStore = EventFactory.givenEvents(events);

        JoinGameCommand joinGameCommand = new JoinGameCommand();

        JoinGameRequest request = new JoinGameRequest(
                MemberId.createRandom(), gameHandle);
        Result<Event, String> result = joinGameCommand.decide(
                request, eventStore.fetch(joinGameCommand.queryFor(request)));

        EventResultAssert.assertThat(result)
                .failed()
                .isEqualTo("Game '" + gameHandle.gameHandle() + "' is full.");
    }

    @Test
    void attemptToJoinGameAlreadyJoinedReturnsFailure() {
        GameHandle gameHandle = new GameHandle("game to be joined again");
        MemberId memberId = MemberId.createRandom();
        GameHandle otherGameHandle = new GameHandle("other game");
        EventStore eventStore = EventFactory.givenEvents(
                gameCreated(gameHandle),
                memberRegistered(memberId),
                playerJoined(gameHandle, memberId),
                gameCreated(otherGameHandle));
        JoinGameCommand joinGameCommand = new JoinGameCommand();

        JoinGameRequest request = new JoinGameRequest(memberId, gameHandle);
        Result<Event, String> result = joinGameCommand.decide(
                request, eventStore.fetch(joinGameCommand.queryFor(request)));

        EventResultAssert.assertThat(result)
                .failed()
                .isEqualTo("Member '" + memberId.uuid() + "' is already in game '" + gameHandle.gameHandle());
    }

    @Test
    void playerAllowedToJoinAnotherGameAfterJoiningGame() {
        GameHandle gameHandle = new GameHandle("first game to be joined");
        MemberId memberId = MemberId.createRandom();
        GameHandle otherGameHandle = new GameHandle("other game to be joined");
        EventStore eventStore = EventFactory.givenEvents(
                gameCreated(gameHandle),
                memberRegistered(memberId),
                playerJoined(gameHandle, memberId),
                gameCreated(otherGameHandle));
        JoinGameCommand joinGameCommand = new JoinGameCommand();

        JoinGameRequest request = new JoinGameRequest(memberId, otherGameHandle);
        Result<Event, String> result = joinGameCommand.decide(
                request, eventStore.fetch(joinGameCommand.queryFor(request)));

        EventResultAssert.assertThat(result)
                .succeeded();
    }

    @Nested
    class DecisionContext {
        @Test
        void emptyEventListThrowsException() {
            assertThatIllegalArgumentException()
                    .isThrownBy(() -> new JoinGameDecisionContext(emptyList()))
                    .withMessage("1 or more events are required");
        }

        @Test
        void gameCreatedEventProjectsToGameNotFull() {
            JoinGameDecisionContext decisionContext =
                    new JoinGameDecisionContext(List.of(gameCreated()));

            assertThat(decisionContext.isGameFull())
                    .as("Only GameCreated, so game should NOT be Full")
                    .isFalse();
        }

        @Test
        void fourPlayerJoinedEventsProjectsToGameFull() {
            GameHandle gameHandle = new GameHandle("game that is full");
            JoinGameDecisionContext decisionContext =
                    new JoinGameDecisionContext(
                            List.of(gameCreated(gameHandle),
                                    playerJoined(gameHandle, MemberId.createRandom()),
                                    playerJoined(gameHandle, MemberId.createRandom()),
                                    playerJoined(gameHandle, MemberId.createRandom()),
                                    playerJoined(gameHandle, MemberId.createRandom())));

            assertThat(decisionContext.isGameFull())
                    .as("After 4 players joined, the game should be Full")
                    .isTrue();
        }

        @Test
        void threePlayerJoinedEventsProjectsToGameNotFull() {
            GameHandle gameHandle = new GameHandle("game that is not full");
            List<Event> events = List.of(gameCreated(gameHandle),
                           playerJoined(gameHandle, MemberId.createRandom()),
                           playerJoined(gameHandle, MemberId.createRandom()),
                           playerJoined(gameHandle, MemberId.createRandom()));
            JoinGameDecisionContext decisionContext =
                    new JoinGameDecisionContext(events);

            assertThat(decisionContext.isGameFull())
                    .as("After only 3 players joined, the game should NOT be Full")
                    .isFalse();
        }

        @Test
        void queryFiltersCorrectListOfEvents() {
            MemberId member1joinedGame1 = MemberId.createRandom();
            GameHandle gameHandle1 = new GameHandle("1");
            GameHandle gameHandle2 = new GameHandle("2");
            MemberId member2joinedGame2 = MemberId.createRandom();
            MemberId member3joinedGame2 = MemberId.createRandom();
            PlayerJoined playerJoinedWithMember1JoinedGame1 = playerJoined(gameHandle1, member1joinedGame1);
            EventStore eventStore = EventFactory.givenEvents(
                    gameCreated(gameHandle1),
                    memberRegistered(member1joinedGame1),
                    playerJoinedWithMember1JoinedGame1,
                    memberRegistered(), // doesn't join any games
                    memberRegistered(member2joinedGame2),
                    memberRegistered(member3joinedGame2),
                    gameCreated(gameHandle2),
                    playerJoined(gameHandle2, member2joinedGame2),
                    playerJoined(gameHandle2, member3joinedGame2));

            Query game1with1player =
                    new JoinGameCommand().queryFor(new JoinGameRequest(member1joinedGame1, gameHandle1));

            assertThat(eventStore.fetch(game1with1player))
                    .map(StoredEvent::payload)
                    .containsExactly(
                            gameCreated(gameHandle1),
                            playerJoinedWithMember1JoinedGame1);
        }

        @Test
        void memberNotAlreadyJoinedGameAllowedToJoin() {
            GameHandle gameHandle = new GameHandle("game under test");
            MemberId memberAlreadyJoined = MemberId.createRandom();
            MemberId memberNotJoinedYet = MemberId.createRandom();
            JoinGameDecisionContext decisionContext =
                    new JoinGameDecisionContext(List.of(
                            gameCreated(gameHandle),
                            playerJoined(gameHandle, memberAlreadyJoined)));

            assertThat(decisionContext.memberAlreadyInGame(memberNotJoinedYet))
                    .as("Member has not joined, so they're not yet in the game")
                    .isFalse();
        }

        @Test
        void sameMemberNotAllowedToJoinGameMoreThanOnce() {
            GameHandle gameHandle = new GameHandle("game under test");
            MemberId memberId1 = MemberId.createRandom();
            MemberId memberId2 = MemberId.createRandom();
            JoinGameDecisionContext decisionContext =
                    new JoinGameDecisionContext(List.of(
                            gameCreated(gameHandle),
                            playerJoined(gameHandle, memberId1),
                            playerJoined(gameHandle, memberId2)));

            assertThat(decisionContext.memberAlreadyInGame(memberId1))
                    .as("Member joined so is in the game")
                    .isTrue();
        }

    }
}