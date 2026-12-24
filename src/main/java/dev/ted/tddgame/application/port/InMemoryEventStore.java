package dev.ted.tddgame.application.port;

import dev.ted.tddgame.jeslib.Event;
import dev.ted.tddgame.jeslib.EventSubscriber;
import dev.ted.tddgame.jeslib.QueryPredicate;
import dev.ted.tddgame.jeslib.Subscribers;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class InMemoryEventStore implements EventStore {
    private final List<StoredEvent> storedEvents = new ArrayList<>();
    private final Subscribers subscribers = new Subscribers();

    @Override
    public StoredEvent append(Event event) {
        // event sequence starts with 1, so +1 existing size
        long nextEventSequence = storedEvents.size() + 1;
        StoredEvent storedEvent = new StoredEvent(
                nextEventSequence,
                event.getClass(),
                UUID.randomUUID(),
                Instant.now(),
                event.tags(),
                event,
                null // commandId
        );

        storedEvents.add(storedEvent);

        subscribers.to(storedEvent).forEach(
                subscriber -> subscriber.apply(storedEvent)
        );

        return storedEvent;
    }

    @Override
    public List<StoredEvent> loadEvents() {
        return List.copyOf(storedEvents);
    }

    @Override
    public void subscribe(EventSubscriber eventSubscriber, QueryPredicate queryPredicate) {
        subscribers.add(eventSubscriber, queryPredicate);
    }

    @Override
    public List<StoredEvent> query(QueryPredicate queryPredicate) {
        return storedEvents.stream()
                           .filter(queryPredicate)
                           .toList();
    }
}