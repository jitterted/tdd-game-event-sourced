package dev.ted.tddgame.jeslib;

import dev.ted.tddgame.application.port.StoredEvent;

import java.util.ArrayList;
import java.util.List;

public class Subscribers {

    private final List<Subscription> subscriptions = new ArrayList<>();

    public List<EventSubscriber> to(StoredEvent storedEvent) {
        return subscriptions
                .stream()
                .filter(subscription -> subscription.matches(storedEvent))
                .map(Subscription::eventSubscriber)
                .toList();
    }

    public void add(EventSubscriber eventSubscriber, QueryPredicate queryPredicate) {
        subscriptions.add(new Subscription(eventSubscriber, queryPredicate));
    }

}

record Subscription(EventSubscriber eventSubscriber, QueryPredicate queryPredicate) {
    boolean matches(StoredEvent storedEvent) {
        return queryPredicate.test(storedEvent);
    }
}