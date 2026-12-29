package dev.ted.tddgame.application;

import dev.ted.tddgame.domain.GameHandle;
import dev.ted.tddgame.domain.MemberId;

public record JoinGameRequest(MemberId memberId, GameHandle gameHandle) {}
