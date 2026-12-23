package dev.ted.tddgame.application.port;

import dev.ted.tddgame.jeslib.Event;
import dev.ted.tddgame.jeslib.EventSubscriber;

import java.util.ArrayList;
import java.util.List;

public class SubscriberThing {

    private List<EventSubscriber> subscribers = new ArrayList<>();

    public List<EventSubscriber> subscribersTo(Event eventType) {
        return List.copyOf(subscribers);
    }

    public void add(EventSubscriber eventSubscriber, QueryPredicate queryPredicate) {
        subscribers.add(eventSubscriber);
    }
}
