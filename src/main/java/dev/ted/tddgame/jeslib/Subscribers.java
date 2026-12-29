package dev.ted.tddgame.jeslib;

import dev.ted.tddgame.application.port.StoredEvent;

import java.util.ArrayList;
import java.util.List;

public class Subscribers {

    private final List<EventSubscriber> subscriptions = new ArrayList<>();

    public List<EventSubscriber> to(StoredEvent storedEvent) {
        return subscriptions
                .stream()
                .filter(subscriber -> subscriber.desiredEvents().matches(storedEvent))
                .toList();
    }

    public void add(EventSubscriber eventSubscriber) {
        subscriptions.add(eventSubscriber);
    }

}
