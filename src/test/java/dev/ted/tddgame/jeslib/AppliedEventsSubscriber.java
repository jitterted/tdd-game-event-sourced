package dev.ted.tddgame.jeslib;

import dev.ted.tddgame.application.port.StoredEvent;

import java.util.ArrayList;
import java.util.List;

class AppliedEventsSubscriber implements EventSubscriber {
    private final List<StoredEvent> eventsApplied = new ArrayList<>();
    private final QueryPredicate queryPredicate;

    public AppliedEventsSubscriber(QueryPredicate queryPredicate) {
        this.queryPredicate = queryPredicate;
    }

    public List<StoredEvent> eventsApplied() {
        return eventsApplied;
    }

    @Override
    public QueryPredicate desiredEvents() {
        return queryPredicate;
    }

    @Override
    public void apply(StoredEvent event) {
        eventsApplied.add(event);
    }
}
