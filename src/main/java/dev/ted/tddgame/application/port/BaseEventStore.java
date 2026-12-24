package dev.ted.tddgame.application.port;

import dev.ted.tddgame.jeslib.Event;
import dev.ted.tddgame.jeslib.EventSubscriber;
import dev.ted.tddgame.jeslib.QueryPredicate;
import dev.ted.tddgame.jeslib.Tag;

import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.lang.reflect.RecordComponent;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public abstract class BaseEventStore implements EventStore {
    public Set<String> tagsFrom(Event event) {
        Set<String> tagStrings = new HashSet<>();
        for (RecordComponent recordComponent : event.getClass().getRecordComponents()) {
            if (Tag.class.isAssignableFrom(recordComponent.getType())) {
                Tag tag;
                try {
                    Method accessor = recordComponent.getAccessor();
                    accessor.setAccessible(true);   // only needed for tests which don't make the records public so they can all be in a single file
                    tag = (Tag) accessor.invoke(event);
                } catch (IllegalAccessException | InvocationTargetException e) {
                    throw new RuntimeException("Invocation of record component accessor failed", e);
                }
                if (tag != null) {
                    tagStrings.add(tag.asString());
                }
            }
        }
        return tagStrings;
    }

    @Override
    public abstract StoredEvent append(Event event);

    @Override
    public abstract List<StoredEvent> loadEvents();

    @Override
    public abstract void subscribe(EventSubscriber eventSubscriber);

    @Override
    public abstract List<StoredEvent> query(QueryPredicate queryPredicate);
}
