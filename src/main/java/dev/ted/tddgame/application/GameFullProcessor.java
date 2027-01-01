package dev.ted.tddgame.application;

import dev.ted.tddgame.application.port.StoredEvent;
import dev.ted.tddgame.domain.GameConfiguration;
import dev.ted.tddgame.domain.GameCreated;
import dev.ted.tddgame.domain.GameHandle;
import dev.ted.tddgame.domain.PlayerJoined;
import dev.ted.tddgame.jeslib.Clause;
import dev.ted.tddgame.jeslib.CommandExecutor;
import dev.ted.tddgame.jeslib.EventSubscriber;
import org.jspecify.annotations.Nullable;

public class GameFullProcessor implements EventSubscriber {
    private @Nullable GameHandle gameHandle;
    private int playerCount;
    private final CommandExecutor commandExecutor;

    public GameFullProcessor(CommandExecutor commandExecutor) {
        this.commandExecutor = commandExecutor;
    }

    @Override
    public Clause desiredEvents() {
        return new Clause(GameCreated.class, PlayerJoined.class);
    }

    @Override
    public void apply(StoredEvent event) {
        switch (event.payload()) {
            case GameCreated gameCreated -> gameHandle = gameCreated.gameHandle();
            case PlayerJoined _ -> playerCount++;
            default -> throw new IllegalStateException("Unexpected event: " + event.payload());
        }
        if (playerCount == GameConfiguration.playerCapacity()) {
//            commandExecutor.execute(new MarkGameAsFullRequest(gameHandle));
        }
    }

}
