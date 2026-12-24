package dev.ted.tddgame.jeslib;

import dev.ted.tddgame.application.port.StoredEvent;

public interface EventSubscriber {
    QueryPredicate query();

    void apply(StoredEvent event);
}
