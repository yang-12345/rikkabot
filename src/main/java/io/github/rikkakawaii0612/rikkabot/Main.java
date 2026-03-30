package io.github.rikkakawaii0612.rikkabot;

import io.github.rikkakawaii0612.rikkabot.contact.RikkaBot;
import io.github.rikkakawaii0612.rikkabot.util.AliasSystem;

public class Main {
    static void main() {
        AliasSystem.loadConfig();

        RikkaBot rikkaBot = new RikkaBot();
        rikkaBot.run();

        // Everlasting Eternity
        try {
            Thread.currentThread().join();
        } catch (InterruptedException e) {
            throw new RuntimeException(e);
        }
    }
}