package io.github.rikkakawaii0612.rikkabot.contact;

import io.github.rikkakawaii0612.rikkabot.util.CommandSystem;
import io.github.rikkakawaii0612.rikkabot.util.Console;
import net.mamoe.mirai.Bot;
import net.mamoe.mirai.contact.Group;
import net.mamoe.mirai.event.EventChannel;
import net.mamoe.mirai.event.events.*;
import net.mamoe.mirai.message.data.At;
import net.mamoe.mirai.utils.BotConfiguration;
import org.jetbrains.annotations.Nullable;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import top.mrxiaom.overflow.BotBuilder;

import java.util.*;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

public class RikkaBot {
    public static final Logger LOGGER = LoggerFactory.getLogger("RikkaBot");

    private final Bot bot;
    private final Map<Long, RikkaGroup> groups;
    // Avoid replying too frequently
    private final Map<Long, Integer> recentHandleTimes = new HashMap<>();
    private final ScheduledExecutorService scheduler;

    // message event multi-threads
    private final Object lock = new Object();

    public RikkaBot() {
        this.groups = new HashMap<>();
        this.scheduler = Executors.newSingleThreadScheduledExecutor();
        this.bot = BotBuilder.reversed(8080)
                .token("")
                .withBotConfiguration(() -> new BotConfiguration() {{
                    this.setBotLoggerSupplier(_ -> new ErrorOnlyLogger());
                }})
                .connect();
    }

    public void run() {
        this.bot.login();

        EventChannel<BotEvent> eventChannel = this.bot.getEventChannel();
        eventChannel.subscribeAlways(GroupMessageEvent.class, this::onReceivedGroupMessage);
        eventChannel.subscribeAlways(BotInvitedJoinGroupRequestEvent.class, BotInvitedJoinGroupRequestEvent::accept);
        eventChannel.subscribeAlways(BotJoinGroupEvent.class,
                event -> this.addGroup(event.getGroupId()));
        eventChannel.subscribeAlways(BotLeaveEvent.class, this::onLeftGroup);

        this.bot.getGroups().forEach(group -> this.addGroup(group.getId()));

        LOGGER.info("Launched. RikkaBot is running...");
        this.startConsoleThread();
        this.scheduler.scheduleAtFixedRate(() -> this.recentHandleTimes.forEach((l, i) -> {
            if (i > 0) {
                this.recentHandleTimes.put(l, i - 1);
            }

            List<RikkaGroup> list = this.groups.values().stream()
                    .filter(group ->
                            group.getLetterGame() != null
                                    && group.getLetterGame().checkTimeOut())
                    .toList();

            list.forEach(group -> {
                group.finishGame();
                LOGGER.info("Letter Game in Group {} has timed out and removed.", group.getId());
                group.getGroup().sendMessage("当前开字母游戏超时，已自动结束。");
            });
        }), 0L, 1000L, TimeUnit.MILLISECONDS);
    }

    public void addGroup(long id) {
        Group group = this.getBot().getGroup(id);
        if (group == null) {
            return;
        }

        this.groups.put(id, new RikkaGroup(group));
        LOGGER.info("Added group {}", id);
    }

    public void stop() {
        LOGGER.info("Stopping RikkaBot...");
        this.bot.close();
    }

    @Nullable
    public RikkaGroup getGroup(long id) {
        return this.groups.get(id);
    }

    private void onReceivedCommand(long id) {
        this.recentHandleTimes.put(id, 1 + this.recentHandleTimes.getOrDefault(id, 0));
    }

    private boolean canHandleCommand(long id) {
        return this.recentHandleTimes.getOrDefault(id, 0) <= 5;
    }

    public Bot getBot() {
        return this.bot;
    }

    private void onLeftGroup(BotLeaveEvent event) {
        this.groups.remove(event.getGroupId());
    }

    private void onReceivedGroupMessage(GroupMessageEvent event) {
        String str = event.getMessage().stream()
                .map(message -> {
                    if (message instanceof At at) {
                        return "@" + at.getTarget();
                    } else {
                        return message.contentToString();
                    }
                }).collect(Collectors.joining());

        if (!str.startsWith("/") && !str.startsWith("!") && !str.startsWith("！")) {
            return;
        }

        Group group = event.getGroup();
        long id = group.getId();

        if (!this.canHandleCommand(id)) {
            LOGGER.warn("Too many command requests in group {}! Latest one sent by {}", id, event.getSenderName());
            return;
        }

        this.onReceivedCommand(id);

        synchronized (this.lock) {
            boolean bl = CommandSystem.GROUP.resolve(new GroupContext(this, this.getGroup(id), event.getSender()), str.substring(1).trim());
            if (bl) {
                LOGGER.info("Replied command {} sent by {} in group {}.", str, event.getSenderName(), group.getId());
            }
        }
    }

    private void startConsoleThread() {
        Thread consoleThread = new Thread(() -> Console.onConsoleThread(this));

        // 设置为守护线程，这样当主线程结束时，这个线程也会自动结束
        consoleThread.setDaemon(true);
        consoleThread.start();
    }
}
