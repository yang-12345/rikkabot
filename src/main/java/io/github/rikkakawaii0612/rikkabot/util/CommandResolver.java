package io.github.rikkakawaii0612.rikkabot.util;

public interface CommandResolver<T> {
    boolean resolve(T context, String[] parameters, String[] args);
}
