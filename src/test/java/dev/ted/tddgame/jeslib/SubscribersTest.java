package dev.ted.tddgame.jeslib;

import dev.ted.tddgame.application.port.StoredEvent;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.*;

class SubscribersTest {

    @Test
    void emptySubscribersReturnsEmptyList() {
        Subscribers subscribers = new Subscribers();

        assertThat(subscribers.to(StoredEvent.forTest(new TestEvent())))
                .isEmpty();
    }

    @Test
    void returnsSubscribersDesiringTheEventType() {
        Subscribers subscribers = new Subscribers();
        EventSubscriber desiredEventSubscriber = new AppliedEventsSubscriber(new QueryPredicate(DesiredEvent.class));
        subscribers.add(desiredEventSubscriber, desiredEventSubscriber.desiredEvents());
        EventSubscriber testEventSubscriber = new AppliedEventsSubscriber(new QueryPredicate(TestEvent.class));
        subscribers.add(testEventSubscriber, testEventSubscriber.desiredEvents());

        StoredEvent desiredStoredEvent = StoredEvent.forTest(new DesiredEvent());
        assertThat(subscribers.to(desiredStoredEvent))
                .containsExactly(desiredEventSubscriber);
    }

    @Test
    void returnsSubscribersDesiringEventTypeAndTag() {
        Subscribers subscribers = new Subscribers();
        EventSubscriber desiredEventWithTagSubscriber = new AppliedEventsSubscriber(
                new QueryPredicate(DesiredTaggedEvent.class, new DesiredTag("desired")));
        subscribers.add(desiredEventWithTagSubscriber, desiredEventWithTagSubscriber.desiredEvents());
        EventSubscriber desiredEventUnwantedTagSubscriber = new AppliedEventsSubscriber(
                new QueryPredicate(DesiredTaggedEvent.class, new DesiredTag("unwanted")));
        subscribers.add(desiredEventUnwantedTagSubscriber, desiredEventUnwantedTagSubscriber.desiredEvents());

        StoredEvent storedEvent = StoredEvent.forTest(new DesiredTaggedEvent(new DesiredTag("desired")));
        assertThat(subscribers.to(storedEvent))
                .containsExactly(desiredEventWithTagSubscriber);
    }

}

record DesiredEvent() implements Event {}

record DesiredTag(String name) implements Tag {
    @Override
    public String asString() {
        return "desired:" + name;
    }
}

record DesiredTaggedEvent(DesiredTag desiredTag) implements Event {}

record UndesiredEvent() implements Event {}

record TestEvent() implements Event {}
