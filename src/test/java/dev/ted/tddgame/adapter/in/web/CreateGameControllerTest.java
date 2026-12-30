package dev.ted.tddgame.adapter.in.web;

import dev.ted.tddgame.application.port.EventStore;
import dev.ted.tddgame.application.port.InMemoryEventStore;
import dev.ted.tddgame.application.port.StoredEvent;
import dev.ted.tddgame.domain.GameCreated;
import dev.ted.tddgame.domain.GameHandle;
import dev.ted.tddgame.jeslib.Query;
import org.junit.jupiter.api.Test;
import org.springframework.ui.ConcurrentModel;
import org.springframework.ui.Model;

import java.security.Principal;

import static org.assertj.core.api.Assertions.*;

class CreateGameControllerTest {

    @Test
    void showCreateGameFormPrepopulatedWithGameHandleAndEmptyTitle() {
        String gameHandle = "leaf-blower-20";
        CreateGameController createGameController = CreateGameController.createForTest(gameHandle);

        Model model = new ConcurrentModel();
        String viewName = createGameController.showCreateGameForm(model);

        assertThat(viewName)
                .isEqualTo("create-game");

        CreateGameForm createGameForm = (CreateGameForm)
                model.getAttribute("createGameForm");
        String emptyTitle = "";
        assertThat(createGameForm)
                .isEqualTo(new CreateGameForm(gameHandle, emptyTitle));
    }

    @Test
    void createGameCommandExecutesCommandAndRedirectsToJoinGamePage() {
        EventStore eventStore = new InMemoryEventStore();
        CreateGameController createGameController = CreateGameController.createForTest(eventStore);

        CreateGameForm createGameForm = new CreateGameForm("funny-ant-60", "The Olive Game 🫒");
        Principal principal = () -> "principal_name"; // Principal.getName() = authName
        createGameController.createGameCommand(principal, createGameForm);

        assertThat(eventStore.fetch(Query.of(GameCreated.class)))
                .as("Expected execution of CreateGameCommand to generate and append a GameCreated event")
                .extracting(StoredEvent::payload)
                .containsExactly(
                        new GameCreated(
                                new GameHandle("funny-ant-60"),
                                "The Olive Game 🫒",
                                "principal_name"));
    }

}