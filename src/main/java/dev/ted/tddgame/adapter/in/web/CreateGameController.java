package dev.ted.tddgame.adapter.in.web;

import com.github.kkuegler.HumanReadableIdGenerator;
import com.github.kkuegler.PermutationBasedHumanReadableIdGenerator;
import dev.ted.tddgame.application.CreateGameRequest;
import dev.ted.tddgame.application.port.EventStore;
import dev.ted.tddgame.application.port.InMemoryEventStore;
import dev.ted.tddgame.domain.GameHandle;
import dev.ted.tddgame.jeslib.CommandExecutor;
import org.jspecify.annotations.NonNull;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;

import java.security.Principal;

@Controller
public class CreateGameController {

    private final HumanReadableIdGenerator idGenerator;
    private final CommandExecutor commandExecutor;

    public CreateGameController(HumanReadableIdGenerator idGenerator,
                                CommandExecutor commandExecutor) {
        this.idGenerator = idGenerator;
        this.commandExecutor = commandExecutor;
    }

    static @NonNull CreateGameController createForTest(String gameHandle) {
        HumanReadableIdGenerator singletonGenerator = () -> gameHandle;
        return new CreateGameController(
                singletonGenerator,
                new CommandExecutor(new InMemoryEventStore()));
    }

    static @NonNull CreateGameController createForTest(EventStore eventStore) {
        return new CreateGameController(
                new PermutationBasedHumanReadableIdGenerator(),
                new CommandExecutor(eventStore));
    }

    @GetMapping("/create-game")
    public String showCreateGameForm(Model model) {
        model.addAttribute("createGameForm",
                           new CreateGameForm(idGenerator.generate(), ""));
        return "create-game";
    }

    @PostMapping("/create-game")
    public String createGameCommand(Principal principal, CreateGameForm createGameForm) {
        commandExecutor.dispatch(
                new CreateGameRequest(
                        principal.getName(),
                        new GameHandle(createGameForm.gameHandle()),
                        createGameForm.title()));
        return "redirect:/lobby";
    }

}
