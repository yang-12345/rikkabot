package io.github.rikkakawaii0612.rikkabot.util;

import io.github.rikkakawaii0612.rikkabot.contact.LetterGame;
import io.github.rikkakawaii0612.rikkabot.contact.RikkaBot;
import io.github.rikkakawaii0612.rikkabot.contact.RikkaGroup;
import io.github.rikkakawaii0612.rikkabot.osu.Beatmap;
import net.mamoe.mirai.contact.Group;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import java.util.Scanner;

// Terminal Commands
public class Console {
    public static final Logger LOGGER = LoggerFactory.getLogger("Console");

    @SuppressWarnings("InfiniteLoopStatement")
    public static void onConsoleThread(RikkaBot bot) {
        Scanner scanner = new Scanner(System.in);
        while (true) {
            try {
                String command = scanner.nextLine();
                if (!command.isEmpty()) {
                    String str = command.startsWith("/") ? command.substring(1) : command;
                    if (!CommandSystem.CONSOLE.resolve(bot, str)) {
                        LOGGER.info("Unknown Command. Use /help for help.");
                    }
                }
            } catch (Exception e) {
                LOGGER.warn("Caught exception while processing console command: ", e);
            }
        }
    }

    public static void register(CommandSystem<RikkaBot> commandSystem) {
        commandSystem.register("help", _ -> commandHelp());
        commandSystem.register("stop", bot -> {
            bot.stop();
            System.exit(0);
        });
        commandSystem.register("status", bot ->
                LOGGER.info("Bot Status: {}", bot.getBot().isOnline() ? "Online" : "Offline"));
        commandSystem.register((_, parameters, _) -> commandReload(parameters));
        commandSystem.register((bot, parameters, _) -> commandSay(bot, parameters));
        commandSystem.register((bot, parameters, _) -> commandQuery(bot, parameters));
        commandSystem.register((bot, parameters, _) -> commandFinishGame(bot, parameters));
    }

    private static void commandHelp() {
        LOGGER.info("Available Commands:");
        LOGGER.info("  /help - Show these texts");
        LOGGER.info("  /reload (aliases|commands) - Reload configs");
        LOGGER.info("  /status - Check whether bot is online");
        LOGGER.info("  /stop - Stop running");
        LOGGER.info("  /say <groupId> <content> - Make bot say something");
        LOGGER.info("  /query <groupId> - Get game info in specific group");
    }

    private static boolean commandReload(String[] parameters) {
        if (!"reload".equalsIgnoreCase(parameters[0])) {
            return false;
        }
        if (parameters.length != 2) {
            LOGGER.info("Usage: /reload (aliases|commands)");
            return true;
        }

        String option = parameters[1];
        switch (option.toLowerCase(Locale.ROOT)) {
            case "aliases" -> AliasSystem.loadConfig();
            case "commands" -> CommandSystem.loadSystems();
            default -> LOGGER.info("Usage: /reload (aliases|commands)");
        }

        return true;
    }

    private static boolean commandSay(RikkaBot bot, String[] parameters) {
        if (!"say".equalsIgnoreCase(parameters[0])) {
            return false;
        }
        if (parameters.length <= 2) {
            LOGGER.info("Usage: /say <groupId> <content>");
            return true;
        }

        try {
            long groupId = Long.parseLong(parameters[1]);
            String message = Arrays.stream(parameters).skip(2).reduce("", String::concat);
            Group group = bot.getBot().getGroup(groupId);
            if (group == null) {
                LOGGER.info("Bot is not in the group or the group doesn't exist.");
                return true;
            }

            group.sendMessage(message);
            LOGGER.info("Sent message to group {}.", groupId);

        } catch (NumberFormatException e) {
            LOGGER.info("Group Id is not a number.");
        }

        return true;
    }

    private static boolean commandQuery(RikkaBot bot, String[] parameters) {
        if (!"query".equalsIgnoreCase(parameters[0])) {
            return false;
        }
        if (parameters.length != 2) {
            LOGGER.info("Usage: /query <groupId>");
            return true;
        }

        try {
            long groupId = Long.parseLong(parameters[1]);
            RikkaGroup group = bot.getGroup(groupId);
            if (group == null) {
                LOGGER.info("Bot is not in the group or the group doesn't exist.");
                return true;
            }

            LetterGame game = group.getLetterGame();
            if (game == null) {
                LOGGER.info("No game in progress in group {}.", groupId);
                return true;
            }

            LOGGER.info("showArtist: {}; opened characters: {}", game.doesShowArtist(), game.getOpenedCharacters());
            List<Beatmap> beatmaps = game.getBeatmaps();
            for (int i = 0; i < beatmaps.size(); i++) {
                Beatmap beatmap = beatmaps.get(i);
                LOGGER.info("{}{} {} - {}", 1 + i, game.isDecrypted(i) ? '.' : '?', beatmap.getArtist(), beatmap.getTitle());
            }

        } catch (NumberFormatException e) {
            LOGGER.info("Group Id is not a number.");
        }

        return true;
    }



    private static boolean commandFinishGame(RikkaBot bot, String[] parameters) {
        if (!"finishGame".equalsIgnoreCase(parameters[0])) {
            return false;
        }
        if (parameters.length != 2) {
            LOGGER.info("Usage: /finishGame <groupId>");
            return true;
        }

        try {
            long groupId = Long.parseLong(parameters[1]);
            RikkaGroup group = bot.getGroup(groupId);
            if (group == null) {
                LOGGER.info("Bot is not in the group or the group doesn't exist.");
                return true;
            }

            LetterGame game = group.getLetterGame();
            if (game == null) {
                LOGGER.info("No game in progress in group {}.", groupId);
                return true;
            }

            group.finishGame();
            LOGGER.info("Terminated game in group {}.", groupId);

        } catch (NumberFormatException e) {
            LOGGER.info("Group Id is not a number.");
        }

        return true;
    }
}
