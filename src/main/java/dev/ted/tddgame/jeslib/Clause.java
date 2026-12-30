package dev.ted.tddgame.jeslib;

import dev.ted.tddgame.application.port.StoredEvent;

import java.util.Set;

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
        boolean tagMatches = se.tags().containsAll(
                tags.stream().map(Tag::asString).toList());
        return eventTypes().contains(se.type()) && tagMatches;
    }
}
