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
    void returnsOnlySubscribersDesiringTheEvent() {
        Subscribers subscribers = new Subscribers();
        AppliedEventsSubscriber desiredEventSubscriber = new AppliedEventsSubscriber();
        subscribers.add(desiredEventSubscriber, new QueryPredicate(DesiredEvent.class));
        AppliedEventsSubscriber testEventSubscriber = new AppliedEventsSubscriber();
        subscribers.add(testEventSubscriber, new QueryPredicate(TestEvent.class));

        StoredEvent desiredStoredEvent = StoredEvent.forTest(new DesiredEvent());
        assertThat(subscribers.to(desiredStoredEvent))
                .containsExactly(desiredEventSubscriber);
    }

}
record DesiredEvent() implements Event {}
record UndesiredEvent() implements Event {}
record TestEvent() implements Event {}
