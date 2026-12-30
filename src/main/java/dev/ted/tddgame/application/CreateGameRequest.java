package dev.ted.tddgame.application;

import dev.ted.tddgame.domain.GameHandle;

public record CreateGameRequest(String creator, GameHandle gameHandle, String titleOfGame) {
}
