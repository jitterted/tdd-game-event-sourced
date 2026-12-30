package dev.ted.tddgame.jeslib;

import dev.ted.tddgame.application.port.StoredEvent;

import java.util.List;

public interface Command<REQUEST> {
    Result<Event, String> decide(REQUEST request, List<StoredEvent> fetchResult);

    Query queryFor(REQUEST request);
}
