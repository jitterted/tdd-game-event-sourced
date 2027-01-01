package dev.ted.tddgame.application;

import dev.ted.tddgame.application.port.StoredEvent;
import dev.ted.tddgame.domain.GameConfiguration;
import dev.ted.tddgame.domain.GameCreated;
import dev.ted.tddgame.domain.GameHandle;
import dev.ted.tddgame.domain.PlayerJoined;
import dev.ted.tddgame.jeslib.CommandExecutor;
import dev.ted.tddgame.jeslib.EventSubscriber;
import dev.ted.tddgame.jeslib.Query;

import java.util.HashMap;
import java.util.Map;

public class GameFullProcessor implements EventSubscriber {
    Map<GameHandle, Integer> playerCountPerGame = new HashMap<>();
    private final CommandExecutor commandExecutor;

    public GameFullProcessor(CommandExecutor commandExecutor) {
        this.commandExecutor = commandExecutor;
    }

    @Override
    public Query desiredEvents() {
        return Query.of(GameCreated.class, PlayerJoined.class);
    }

    @Override
    public void apply(StoredEvent event) {
        switch (event.payload()) {
            case GameCreated gameCreated ->
                    playerCountPerGame.put(gameCreated.gameHandle(), 0);
            case PlayerJoined playerJoined -> {
                GameHandle gameHandle = playerJoined.gameHandle();
                int newPlayerCount = playerCountPerGame.getOrDefault(gameHandle, 0) + 1;
                playerCountPerGame.put(gameHandle, newPlayerCount);
                if (newPlayerCount == GameConfiguration.playerCapacity()) {
                    commandExecutor.dispatch(new MarkGameAsFullRequest(gameHandle));
                }
            }
            default -> throw new IllegalStateException("Unexpected event: " + event.payload());
        }
    }

}
