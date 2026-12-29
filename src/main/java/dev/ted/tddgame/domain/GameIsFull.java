package dev.ted.tddgame.domain;

import dev.ted.tddgame.jeslib.Event;

public record GameIsFull(GameHandle gameHandle) implements Event {
}
