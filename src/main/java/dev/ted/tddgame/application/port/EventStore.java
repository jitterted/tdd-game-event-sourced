package dev.ted.tddgame.application.port;

import dev.ted.tddgame.jeslib.Event;
import dev.ted.tddgame.jeslib.EventSubscriber;
import dev.ted.tddgame.jeslib.Query;

import java.util.List;

public interface EventStore {

    StoredEvent append(Event event);

    List<StoredEvent> loadEvents();

    void subscribe(EventSubscriber eventSubscriber);

    List<StoredEvent> fetch(Query query);
}
