package io.github.rikkakawaii0612.rikkabot.contact;

import net.mamoe.mirai.utils.MiraiLogger;
import org.jetbrains.annotations.Nullable;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class ErrorOnlyLogger implements MiraiLogger {
    private static final Logger LOGGER = LoggerFactory.getLogger("Mirai");

    public ErrorOnlyLogger() {
    }

    @Override
    public void verbose(@Nullable String s, @Nullable Throwable throwable) {
    }

    @Override
    public void debug(@Nullable String s) {
    }

    @Override
    public void info(@Nullable String s, @Nullable Throwable throwable) {
    }

    @Override
    public void warning(@Nullable String s, @Nullable Throwable throwable) {
        LOGGER.warn(s, throwable);
    }

    @Nullable
    @Override
    public String getIdentity() {
        return "rikka-bot-mirai";
    }

    @Override
    public boolean isEnabled() {
        return true;
    }

    @Override
    public void debug(@Nullable String s, @Nullable Throwable throwable) {
    }

    @Override
    public void error(@Nullable String s, @Nullable Throwable throwable) {
        LOGGER.error(s, throwable);
    }

    // 必须实现的接口方法（可空实现）
    @Override
    public boolean isVerboseEnabled() {
        return false;
    }

    @Override
    public boolean isInfoEnabled() {
        return false;

    }
    @Override
    public boolean isWarningEnabled() {
        return true;
    }

    @Override
    public boolean isErrorEnabled() {
        return true;
    }

    // 其他接口方法（如 verbose, info, warning, error 的重载）可类似实现，只处理 error
    @Override
    public void verbose(@Nullable String s) {
    }

    @Override
    public void info(@Nullable String s) {
    }

    @Override
    public void warning(@Nullable String s) {
        if (s != null) {
            LOGGER.warn(s);
        }
    }

    @Override
    public void error(@Nullable String s) {
        if (s != null) {
            LOGGER.error(s);
        }
    }
}