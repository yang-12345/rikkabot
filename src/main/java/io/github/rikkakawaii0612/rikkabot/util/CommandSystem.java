package io.github.rikkakawaii0612.rikkabot.util;

import io.github.rikkakawaii0612.rikkabot.contact.BotCommands;
import io.github.rikkakawaii0612.rikkabot.contact.GroupContext;
import io.github.rikkakawaii0612.rikkabot.contact.RikkaBot;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.*;
import java.util.function.Consumer;
import java.util.function.Supplier;

public class CommandSystem<T> {
    public static final Logger LOGGER = LoggerFactory.getLogger("CommandSystem");

    private static final List<CommandSystem<?>> COMMAND_SYSTEMS = new ArrayList<>();

    public static final CommandSystem<RikkaBot> CONSOLE = registerSystem("console");
    public static final CommandSystem<GroupContext> GROUP = registerSystem("group");

    private final String name;
    private final List<Supplier<CommandResolver<T>>> registerEvents = new ArrayList<>();
    private final List<CommandResolver<T>> resolvers;

    private CommandSystem(String name) {
        this.name = name;
        this.resolvers = new ArrayList<>();
    }

    public static void loadSystems() {
        COMMAND_SYSTEMS.forEach(CommandSystem::load);
        LOGGER.info("Finished Loading {} command systems.", COMMAND_SYSTEMS.size());
    }

    public void load() {
        this.resolvers.clear();
        this.registerEvents.forEach(supplier -> this.resolvers.add(supplier.get()));
        LOGGER.info("Loaded {} command resolvers for command system '{}'", this.resolvers.size(), this.name);
    }

    public void register(CommandResolver<T> resolver) {
        this.registerEvents.add(() -> resolver);
    }

    public void register(String head, Consumer<T> action) {
        this.register((context, parameters, _) -> {
            if (parameters.length == 1 && head.equalsIgnoreCase(parameters[0])) {
                action.accept(context);
                return true;
            }
            return false;
        });
    }

    public boolean resolve(T context, String line) {
        String[] arr = line.split(" +");
        int argsLen = 0;
        for (int i = arr.length - 1; i >= 0; i--) {
            if (arr[i].startsWith("+")) {
                argsLen++;
            } else {
                break;
            }
        }
        String[] parameters = new String[arr.length - argsLen];
        System.arraycopy(arr, 0, parameters, 0, parameters.length);
        if (parameters.length == 0) {
            return false;
        }
        String[] args = new String[argsLen];
        System.arraycopy(arr, parameters.length, args, 0, argsLen);
        for (int i = 0; i < args.length; i++) {
            args[i] = args[i].substring(1);
        }
        for (CommandResolver<T> resolver : this.resolvers) {
            if (resolver.resolve(context, parameters, args)) {
                return true;
            }
        }
        return false;
    }

    static {
        Console.register(CONSOLE);
        BotCommands.register(GROUP);

        loadSystems();
    }

    public static <T> CommandSystem<T> registerSystem(String name) {
        CommandSystem<T> commandSystem = new CommandSystem<>(name);
        COMMAND_SYSTEMS.add(commandSystem);
        return commandSystem;
    }
}
