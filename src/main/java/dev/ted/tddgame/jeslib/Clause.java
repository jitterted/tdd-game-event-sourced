package dev.ted.tddgame.jeslib;

import dev.ted.tddgame.application.port.StoredEvent;

import java.util.Set;
import java.util.function.Predicate;
import java.util.stream.Collectors;

public record Clause(Set<Class<? extends Event>> eventTypes,
                     Set<Tag> tags) {

    @SafeVarargs
    public Clause(Class<? extends Event>... eventTypes) {
        this(Set.of(eventTypes), Set.of());
    }

    public Clause(Class<? extends Event> eventType, Tag tag) {
        this(Set.of(eventType), Set.of(tag));
    }

    public Clause(Class<? extends Event> eventType, Set<Tag> tags) {
        this(Set.of(eventType), tags);
    }

    public boolean matches(StoredEvent se) {
        Predicate<StoredEvent> tagMatchPredicate =
                storedEvent -> storedEvent
                        .tags()
                        .containsAll(
                                tags()
                                        .stream().map(Tag::asString)
                                        .collect(Collectors.toSet()));
        if (tags().isEmpty()) {
            tagMatchPredicate = _ -> true;
        }
        Predicate<StoredEvent> eventMatchPredicate = storedEvent -> eventTypes()
                .contains(storedEvent.type());
        Predicate<StoredEvent> wholePredicate = tagMatchPredicate.and(eventMatchPredicate);
        return wholePredicate.test(se);
    }
}
