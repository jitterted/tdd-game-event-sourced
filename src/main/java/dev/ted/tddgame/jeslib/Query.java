package dev.ted.tddgame.jeslib;

import dev.ted.tddgame.application.port.StoredEvent;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;

import static java.util.Collections.emptyList;

public class Query {
    private final List<Clause> clauses;

    public Query(List<Clause> clauses) {
        this.clauses = clauses;
    }

    @SafeVarargs
    public static Query of(Class<? extends Event>... eventType) {
        List<Clause> clauses = List.of(new Clause(Set.of(eventType), Set.of()));
        return new Query(clauses);
    }

    public static Query of(Class<? extends Event> eventType, Tag tag) {
        List<Clause> clauses = List.of(
                new Clause(Set.of(eventType), Set.of(tag)));
        return new Query(clauses);
    }

    public static Query of(Class<? extends Event> eventType, Set<Tag> tags) {
        return new Query(List.of(new Clause(eventType, tags)));
    }

    public static Query or(Query first, Query second) {
        List<Clause> allClauses = new ArrayList<>(first.clauses);
        allClauses.addAll(second.clauses);
        return new Query(allClauses);
    }

    public static Query empty() {
        return new Query(emptyList());
    }

    public boolean matches(StoredEvent storedEvent) {
        return clauses.stream().anyMatch(clause -> clause.matches(storedEvent));
    }
}
