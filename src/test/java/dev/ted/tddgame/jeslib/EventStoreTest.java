package dev.ted.tddgame.jeslib;

import dev.ted.tddgame.application.port.EventStore;
import dev.ted.tddgame.application.port.InMemoryEventStore;
import dev.ted.tddgame.application.port.StoredEvent;
import dev.ted.tddgame.domain.EventFactory;
import dev.ted.tddgame.domain.GameCreated;
import dev.ted.tddgame.domain.MemberId;
import dev.ted.tddgame.domain.MemberRegistered;
import dev.ted.tddgame.domain.PlayerJoined;
import dev.ted.tddgame.domain.Username;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.UUID;

import static org.assertj.core.api.Assertions.*;

class EventStoreTest {

    @Test
    void eventAssignedEventSequenceStartingWith1WhenAppendedAndReturned() {
        EventStore eventStore = new InMemoryEventStore();

        StoredEvent eventWithSequence = eventStore.append(EventFactory.gameCreated());

        assertThat(eventWithSequence.sequence())
                .isEqualTo(1L);
    }

    @Test
    void twoEventsAppendedGetSequenceNumbersInOrderOfAppending() {
        EventStore eventStore = new InMemoryEventStore();
        Event firstEvent = EventFactory.gameCreatedWithTitle("first");
        Event secondEvent = EventFactory.gameCreatedWithTitle("second");
        List<StoredEvent> eventsWithSequence = new ArrayList<>();

        eventsWithSequence.add(eventStore.append(firstEvent));
        eventsWithSequence.add(eventStore.append(secondEvent));

        assertThat(eventsWithSequence)
                .extracting(StoredEvent::sequence)
                .containsExactly(1L, 2L);
        assertThat(eventsWithSequence)
                .map(StoredEvent::payload)
                .extracting(event -> ((GameCreated) event).title())
                .containsExactly("first", "second");
    }

    @Test
    void subscriberNotNotifiedForEventsNotSubscribed() {
        EventStore eventStore = new InMemoryEventStore();
        AppliedEventsSubscriber subscriber = new AppliedEventsSubscriber(new Clause(PlayerJoined.class));
        eventStore.subscribe(subscriber);

        eventStore.append(EventFactory.memberRegistered());

        assertThat(subscriber.eventsApplied())
                .as("Should not have been notified of any events: was interested in PlayerJoined, only MemberRegistered was appended")
                .isEmpty();
    }

    @Test
    void subscriberNotifiedOnlyWhenDesiredEventAppended() {
        EventStore eventStore = new InMemoryEventStore();
        AppliedEventsSubscriber subscriber = new AppliedEventsSubscriber(new Clause(GameCreated.class));
        eventStore.subscribe(subscriber);

        eventStore.append(EventFactory.gameCreated());

        assertThat(subscriber.eventsApplied())
                .hasSize(1)
                .extracting(StoredEvent::sequence)
                .first()
                .isNotNull();
        assertThat(subscriber.eventsApplied())
                .first()
                .extracting(StoredEvent::payload)
                .isExactlyInstanceOf(GameCreated.class);
    }

    @Nested
    class TaggingStoredEvents {
        @Test
        void appendAddsTagPropertiesToTagsMetadata() {
            EventStore eventStore = new InMemoryEventStore();

            GameCreated gameCreated = EventFactory.gameCreatedWithTitle("title");
            StoredEvent storedEvent = eventStore.append(gameCreated);

            assertThat(storedEvent.tags())
                    .containsExactly(gameCreated.gameHandle().asString());
        }

    }

    @Nested
    class EventTest {

        @Test
        void allEventComponentsThatAreTagsConvertedToStrings() {
            UUID uuid = UUID.randomUUID();
            Event event = new MemberRegistered(
                    new Username("member_username"),
                    new MemberId(uuid));

            Set<String> tagStrings = new InMemoryEventStore().tagsFrom(event);

            assertThat(tagStrings)
                    .containsExactlyInAnyOrder(
                            "username:member_username",
                            "member:" + uuid);
        }

        @Test
        void tagsIncludesComponentThatImplementsTagViaSubInterface() {
            Event event = new IndirectTaggedEvent(new IndirectTagId("42"));

            assertThat(new InMemoryEventStore().tagsFrom(event))
                    .as("Tag implemented via a sub-interface of Tag should be included")
                    .containsExactly("indirect:42");
        }

        @Test
        void tagsIncludesComponentDeclaredAsTagInterface() {
            Event event = new TaggedEvent(new IndirectTagId("42"));

            assertThat(new InMemoryEventStore().tagsFrom(event))
                    .as("Component declared as the Tag interface itself should be included")
                    .containsExactly("indirect:42");
        }

    }

    static record IndirectTagId(String value) implements DirectSubinterfaceOfTag {
        @Override
        public String asString() {
            return "indirect:" + value;
        }

    }

    static interface DirectSubinterfaceOfTag extends Tag {
    }

    static record TaggedEvent(Tag tag) implements Event {
    }

    static record IndirectTaggedEvent(IndirectTagId id) implements Event {
    }
}
