package io.github.rikkakawaii0612.rikkabot.osu;

import java.util.Locale;

public enum PlayMode {
    STANDARD("osu"),
    TAIKO("taiko"),
    CATCH("fruits"),
    MANIA("mania");

    private final String name;

    PlayMode(String name) {
        this.name = name;
    }

    public String getName() {
        return this.name;
    }

    public static PlayMode of(String str) {
        return switch (str.toLowerCase(Locale.ROOT)) {
            case "osu", "standard", "std" -> STANDARD;
            case "taiko" -> TAIKO;
            case "catch", "fruit", "fruits" -> CATCH;
            case "mania" -> MANIA;
            default -> null;
        };
    }
}
