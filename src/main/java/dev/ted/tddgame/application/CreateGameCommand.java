package dev.ted.tddgame.application;

import dev.ted.tddgame.application.port.StoredEvent;
import dev.ted.tddgame.domain.GameCreated;
import dev.ted.tddgame.jeslib.Command;
import dev.ted.tddgame.jeslib.Event;
import dev.ted.tddgame.jeslib.Query;
import dev.ted.tddgame.jeslib.Result;

import java.util.List;

public class CreateGameCommand implements Command<CreateGameRequest>  {

    @Override
    public Result<Event, String> decide(CreateGameRequest request, List<StoredEvent> fetchResult) {
        Event event = new GameCreated(request.gameHandle(), request.titleOfGame(), request.creator());
        return Result.success(event);
    }

    @Override
    public Query queryFor(CreateGameRequest request) {
        return Query.empty();
    }

}
