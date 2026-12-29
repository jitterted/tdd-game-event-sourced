package dev.ted.tddgame.jeslib;

import dev.ted.tddgame.application.port.StoredEvent;

import java.util.ArrayList;
import java.util.List;

class AppliedEventsSubscriber implements EventSubscriber {
    private final List<StoredEvent> eventsApplied = new ArrayList<>();
    private final Clause clause;

    public AppliedEventsSubscriber(Clause clause) {
        this.clause = clause;
    }

    public List<StoredEvent> eventsApplied() {
        return eventsApplied;
    }

    @Override
    public Clause desiredEvents() {
        return clause;
    }

    @Override
    public void apply(StoredEvent event) {
        eventsApplied.add(event);
    }
}
