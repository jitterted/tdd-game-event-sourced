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
        EventSubscriber desiredEventSubscriber = new AppliedEventsSubscriber();
        subscribers.add(desiredEventSubscriber, new QueryPredicate(DesiredEvent.class));
        EventSubscriber testEventSubscriber = new AppliedEventsSubscriber();
        subscribers.add(testEventSubscriber, new QueryPredicate(TestEvent.class));

        StoredEvent desiredStoredEvent = StoredEvent.forTest(new DesiredEvent());
        assertThat(subscribers.to(desiredStoredEvent))
                .containsExactly(desiredEventSubscriber);
    }

    @Test
    void returnsSubscribersDesiringEventTypeAndTag() {
        Subscribers subscribers = new Subscribers();
        EventSubscriber desiredEventWithTagSubscriber = new AppliedEventsSubscriber();
        subscribers.add(desiredEventWithTagSubscriber,
                        new QueryPredicate(DesiredTaggedEvent.class,
                                           new DesiredTag("desired")));
        EventSubscriber desiredEventUnwantedTagSubscriber = new AppliedEventsSubscriber();
        subscribers.add(desiredEventUnwantedTagSubscriber,
                        new QueryPredicate(DesiredTaggedEvent.class,
                                           new DesiredTag("unwanted")));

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
