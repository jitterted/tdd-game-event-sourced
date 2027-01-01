package dev.ted.tddgame.application;

import dev.ted.tddgame.domain.GameHandle;
import dev.ted.tddgame.domain.MemberId;
import dev.ted.tddgame.domain.PlayerId;
import dev.ted.tddgame.domain.PlayerJoined;
import dev.ted.tddgame.jeslib.Event;
import dev.ted.tddgame.jeslib.Result;
import org.assertj.core.api.Assertions;
import org.junit.jupiter.api.Test;

class EventResultAssertTest {

    @Test
    void hasNonNullValuesWhenAllTagsHaveValues() {
        Result<Event, String> result = Result.success(
                new PlayerJoined(
                        MemberId.createRandom(),
                        PlayerId.createRandom(),
                        new GameHandle("irrelevant-game")));

        EventResultAssert.assertThat(result)
                .succeeded()
                .isOfType(PlayerJoined.class)
                .hasNonNullValuesFor(
                        PlayerJoined::memberId,
                        PlayerJoined::playerId);
    }

    @Test
    void containsValuesForTagsFailsWhenTagIsNull() {
        @SuppressWarnings({"DataFlowIssue", "NullAway"}) // allow null below
        Result<Event, String> result = Result.success(
                new PlayerJoined(
                        MemberId.createRandom(),
                        null,
                        new GameHandle("irrelevant-game")));

        Assertions.assertThatExceptionOfType(AssertionError.class)
                .isThrownBy(() -> EventResultAssert.assertThat(result)
                        .succeeded()
                        .isOfType(PlayerJoined.class)
                        .hasNonNullValuesFor(PlayerJoined::memberId,
                                PlayerJoined::playerId))
                .withMessageContaining("Tag accessor returned null");
    }

}