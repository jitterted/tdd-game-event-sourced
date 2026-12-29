package dev.ted.tddgame.application;

import dev.ted.tddgame.application.port.StoredEvent;
import dev.ted.tddgame.domain.GameConfiguration;
import dev.ted.tddgame.domain.GameCreated;
import dev.ted.tddgame.domain.GameHandle;
import dev.ted.tddgame.domain.PlayerJoined;
import dev.ted.tddgame.jeslib.Clause;
import dev.ted.tddgame.jeslib.EventSubscriber;

public class GameFullProcessor implements EventSubscriber {
    private GameHandle gameHandle;
    private int playerCount;
    private final MarkGameAsFullCommand markGameAsFull;

    public GameFullProcessor(MarkGameAsFullCommand markGameAsFull) {
        this.markGameAsFull = markGameAsFull;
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
            markGameAsFull.execute(new MarkGameAsFullCommand.MarkGameAsFullRequest(gameHandle));
        }
    }

}
