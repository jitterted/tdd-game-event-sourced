package dev.ted.tddgame.jeslib;

import dev.ted.tddgame.application.port.StoredEvent;

import java.util.ArrayList;
import java.util.List;

class AppliedEventsSubscriber implements EventSubscriber {
    private final List<StoredEvent> eventsApplied = new ArrayList<>();

    public List<StoredEvent> eventsApplied() {
        return eventsApplied;
    }

    @Override
    public void apply(StoredEvent event) {
        eventsApplied.add(event);
    }
}
