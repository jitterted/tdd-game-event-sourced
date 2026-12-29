package dev.ted.tddgame.jeslib;

import dev.ted.tddgame.application.port.StoredEvent;

public interface EventSubscriber {
    Clause desiredEvents();

    void apply(StoredEvent event);
}
