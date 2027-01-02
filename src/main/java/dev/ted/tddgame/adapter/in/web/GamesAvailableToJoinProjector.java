package dev.ted.tddgame.adapter.in.web;

import dev.ted.tddgame.application.port.StoredEvent;
import dev.ted.tddgame.domain.GameCreated;
import dev.ted.tddgame.domain.MemberId;
import dev.ted.tddgame.domain.MemberRegistered;
import dev.ted.tddgame.domain.PlayerJoined;
import dev.ted.tddgame.domain.Username;
import dev.ted.tddgame.jeslib.EventSubscriber;
import dev.ted.tddgame.jeslib.Query;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;

public class GamesAvailableToJoinProjector implements EventSubscriber {
    private final GamesAvailableToJoin gamesAvailableToJoin = new GamesAvailableToJoin();
    private final Map<MemberId, Username> members = new HashMap<>();

    public GamesAvailableToJoin projection() {
        return gamesAvailableToJoin;
    }

    @Override
    public Query desiredEvents() {
        return Query.of(GameCreated.class, MemberRegistered.class, PlayerJoined.class);
    }

    @Override
    public void apply(StoredEvent event) {
        switch (event.payload()) {
            case GameCreated gameCreated -> gamesAvailableToJoin.add(new GamesAvailableToJoin
                    .AvailableGame(gameCreated.gameHandle().gameHandle(),
                                   gameCreated.title(), new ArrayList<>()));
            case PlayerJoined playerJoined -> gamesAvailableToJoin.addPlayer(
                    playerJoined.gameHandle(),
                    members.getOrDefault(playerJoined.memberId(), new Username("Unknown Member?")));
            case MemberRegistered memberRegistered ->
                    members.put(memberRegistered.memberId(), memberRegistered.username());
            default -> {
            }
        }
    }
}
