package dev.ted.tddgame.application.port;

import dev.ted.tddgame.jeslib.Event;
import dev.ted.tddgame.jeslib.EventSubscriber;
import dev.ted.tddgame.jeslib.Tag;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.function.Predicate;
import java.util.stream.Collectors;

public class InMemoryEventStore implements EventStore {
    private final List<StoredEvent> storedEvents = new ArrayList<>();
//    private final List<EventSubscriber> subscribers = new ArrayList<>();
    private final SubscriberThing thing = new SubscriberThing();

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

        List<EventSubscriber> whichSubscribersDesireThisEvent = thing.subscribersTo(event);
        whichSubscribersDesireThisEvent.forEach(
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
        thing.add(eventSubscriber, queryPredicate);
    }

    @Override
    public List<StoredEvent> query(QueryPredicate queryPredicate) {
        Predicate<StoredEvent> tagMatchPredicate =
                storedEvent -> storedEvent
                        .tags()
                        .containsAll(
                                queryPredicate
                                        .tags()
                                        .stream().map(Tag::asString)
                                        .collect(Collectors.toSet()));
        if (queryPredicate.tags().isEmpty()) {
            tagMatchPredicate = _ -> true;
        }
        return storedEvents.stream()
                           .filter(storedEvent -> queryPredicate
                                   .eventTypes()
                                   .contains(storedEvent.type()))
                           .filter(tagMatchPredicate)
                           .toList();
    }
}