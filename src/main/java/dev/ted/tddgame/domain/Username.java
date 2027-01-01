package dev.ted.tddgame.domain;

import dev.ted.tddgame.jeslib.Tag;

public record Username(String username) implements Tag {
    public static Username of(String username) {
        return new Username(username);
    }

    @Override
    public String asString() {
        return "username:" + username;
    }
}
