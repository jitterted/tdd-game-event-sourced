package dev.ted.tddgame.jeslib;

import dev.ted.tddgame.application.port.StoredEvent;

public interface EventSubscriber {
    QueryPredicate desiredEvents();

    void apply(StoredEvent event);
}
