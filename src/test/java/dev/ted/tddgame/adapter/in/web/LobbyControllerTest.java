package dev.ted.tddgame.adapter.in.web;

import dev.ted.tddgame.application.Members;
import dev.ted.tddgame.application.port.EventStore;
import dev.ted.tddgame.application.port.InMemoryEventStore;
import dev.ted.tddgame.application.port.StoredEvent;
import dev.ted.tddgame.domain.GameHandle;
import dev.ted.tddgame.domain.MemberId;
import dev.ted.tddgame.domain.MemberRegistered;
import dev.ted.tddgame.domain.PlayerJoined;
import dev.ted.tddgame.domain.Username;
import dev.ted.tddgame.jeslib.CommandExecutor;
import dev.ted.tddgame.jeslib.Query;
import org.assertj.core.api.InstanceOfAssertFactories;
import org.junit.jupiter.api.Test;
import org.springframework.ui.ConcurrentModel;
import org.springframework.ui.Model;

import java.util.Set;

import static dev.ted.tddgame.domain.EventFactory.gameCreated;
import static dev.ted.tddgame.domain.EventFactory.gameCreatedWithTitle;
import static dev.ted.tddgame.domain.EventFactory.memberRegistered;
import static org.assertj.core.api.Assertions.*;

class LobbyControllerTest {

    @Test
    void whenUserNotRegisteredAsMember_redirectsToRegistrationPage() {
        GamesAvailableToJoinProjector projector = new GamesAvailableToJoinProjector();
        EventStore eventStore = new InMemoryEventStore();
        CommandExecutor commandExecutor = new CommandExecutor(eventStore);
        eventStore.append(memberRegistered("registered username"));
        LobbyController lobbyController = new LobbyController(commandExecutor, projector, new Members(eventStore));

        Model model = new ConcurrentModel();
        String viewName = lobbyController.showLobby(() -> "unregistered username", model);

        assertThat(viewName)
                .isEqualTo("redirect:/register");
        assertThat(model.containsAttribute("availableGames"))
                .as("For unregistered member, we shouldn't be populating the model as we'll be redirecting anyway")
                .isFalse();
    }

    @Test
    void whenUserIsRegisteredAsMember_showLobbyPopulatesModelWithAvailableGames() {
        EventStore eventStore = new InMemoryEventStore();
        CommandExecutor commandExecutor = new CommandExecutor(eventStore);
        GamesAvailableToJoinProjector projector = new GamesAvailableToJoinProjector();
        eventStore.subscribe(projector);
        eventStore.append(gameCreatedWithTitle("First Game Title"));
        String registeredUsername = "registered username";
        eventStore.append(memberRegistered(registeredUsername));
        LobbyController lobbyController = new LobbyController(commandExecutor, projector, new Members(eventStore));

        Model model = new ConcurrentModel();
        String viewName = lobbyController.showLobby(
                () -> registeredUsername,
                model);

        assertThat(viewName)
                .isEqualTo("lobby");

        assertThat(model.asMap())
                .extractingByKey("availableGames", InstanceOfAssertFactories.list(GamesAvailableToJoin.AvailableGame.class))
                .extracting(GamesAvailableToJoin.AvailableGame::title)
                .containsExactly("First Game Title");
    }

    @Test
    void memberJoinGame_gameContainsPlayer() {
        EventStore eventStore = new InMemoryEventStore();
        CommandExecutor commandExecutor = new CommandExecutor(eventStore);
        GamesAvailableToJoinProjector projector = new GamesAvailableToJoinProjector();
        eventStore.subscribe(projector);
        String registeredUsername = "registered username";
        MemberId registeredMemberId = MemberId.createRandom();
        eventStore.append(new MemberRegistered(new Username(registeredUsername),
                                               registeredMemberId));
        String gameHandleString = "game-to-join";
        GameHandle gameHandle = new GameHandle(gameHandleString);
        eventStore.append(gameCreated(gameHandle));

        LobbyController lobbyController = new LobbyController(
                commandExecutor, projector, new Members(eventStore));

        String viewName = lobbyController.joinGame(
                () -> registeredUsername,
                gameHandleString);

        assertThat(viewName)
                .isEqualTo("redirect:/game");
        Query query = Query.of(PlayerJoined.class,
                               Set.of(gameHandle, registeredMemberId));
        assertThat(eventStore.fetch(query))
                .extracting(StoredEvent::payload)
                .hasExactlyElementsOfTypes(PlayerJoined.class);
    }

}

