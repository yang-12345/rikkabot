package io.github.rikkakawaii0612.rikkabot.contact;

import net.mamoe.mirai.contact.Member;

public record GroupContext(RikkaBot bot, RikkaGroup group, Member sender) {
}
