package dev.ted.tddgame.jeslib;

import dev.ted.tddgame.application.port.StoredEvent;
import dev.ted.tddgame.domain.GameCreated;
import dev.ted.tddgame.domain.MemberRegistered;
import dev.ted.tddgame.domain.PlayerJoined;

import java.util.Set;
import java.util.function.Predicate;
import java.util.stream.Collectors;

public record QueryPredicate(Set<Class<? extends Event>> eventTypes,
                             Set<Tag> tags) implements Predicate<StoredEvent> {

    @Deprecated // temporary for refactoring EventStore.subscribe()
    public static QueryPredicate allEvents() {
        return new QueryPredicate(Set.of(GameCreated.class, MemberRegistered.class, PlayerJoined.class));
    }

    public QueryPredicate(Class<? extends Event> eventType, Tag tag) {
        this(Set.of(eventType), Set.of(tag));
    }

    public QueryPredicate(Class<? extends Event> eventType) {
        this(Set.of(eventType), Set.of());
    }

    public QueryPredicate(Set<Class<? extends Event>> eventTypes) {
        this(eventTypes, Set.of());
    }

    public QueryPredicate(Set<Class<? extends Event>> eventTypes, Tag tag) {
        this(eventTypes, Set.of(tag));
    }

    public QueryPredicate(Class<? extends Event> eventType, Set<Tag> tags) {
        this(Set.of(eventType), tags);
    }

    @Override
    public boolean test(StoredEvent se) {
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
