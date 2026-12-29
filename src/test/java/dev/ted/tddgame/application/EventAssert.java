package dev.ted.tddgame.application;

import dev.ted.tddgame.application.port.InMemoryEventStore;
import dev.ted.tddgame.domain.GameHandle;
import dev.ted.tddgame.domain.MemberId;
import dev.ted.tddgame.jeslib.Event;
import dev.ted.tddgame.jeslib.Tag;
import org.assertj.core.api.AbstractObjectAssert;
import org.assertj.core.api.Assertions;
import org.assertj.core.api.ObjectAssert;

import java.util.Set;
import java.util.function.Function;

@SuppressWarnings("UnusedReturnValue")
public class EventAssert<E extends Event> extends AbstractObjectAssert<EventAssert<E>, E> {

    public EventAssert(E event) {
        super(event, EventAssert.class);
    }

    public EventAssert<E> containsTagValues(GameHandle gameHandle, MemberId memberId) {
        Set<String> expectedTags = Set.of(gameHandle.asString(),
                                          memberId.asString());

        Assertions.assertThat(new InMemoryEventStore().tagsFrom(actual))
                  .as("Did not match all expected TAGS")
                  .containsAll(expectedTags);

        return this;
    }

    public <CONCRETE extends Event> EventAssert<CONCRETE> isOfType(Class<CONCRETE> eventType) {
        isExactlyInstanceOf(eventType);
        return new EventAssert<>(eventType.cast(actual));
    }

    public ObjectAssert<E> event() {
        return new ObjectAssert<>(actual);
    }

    @SafeVarargs
    public final EventAssert<E> hasNonNullValuesFor(Function<E, ? extends Tag>... tagAccessors) {
        for (Function<E, ? extends Tag> tagAccessor : tagAccessors) {
            Assertions.assertThat(tagAccessor.apply(actual))
                      .as("Tag accessor returned null")
                      .isNotNull();
        }

        return this;
    }
}
