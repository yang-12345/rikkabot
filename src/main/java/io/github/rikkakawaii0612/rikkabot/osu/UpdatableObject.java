package io.github.rikkakawaii0612.rikkabot.osu;

import org.jetbrains.annotations.Contract;

import java.util.Objects;

public abstract class UpdatableObject {
    private final long id;
    private volatile long lastUpdatedTime = Long.MIN_VALUE;
    private final Object lock = new Object();

    protected UpdatableObject(long id) {
        this.id = id;
    }

    @Contract(pure = true)
    public final long getId() {
        return this.id;
    }

    protected void checkUpdate() {
        double l = this.getUpdateInterval();
        if (System.nanoTime() > this.lastUpdatedTime + l) {
            synchronized (this.lock) {
                if (System.nanoTime() > this.lastUpdatedTime + l) {
                    this.update();
                    this.markUpdated();
                }
            }
        }
    }

    public abstract boolean update();

    protected void markUpdated() {
        this.lastUpdatedTime = System.nanoTime();
    }

    public boolean checkValid() {
        synchronized (this.lock) {
            boolean bl = this.update();
            this.markUpdated();
            return bl;
        }
    }

    @Override
    public boolean equals(Object obj) {
        if (obj == this) return true;
        if (obj == null || obj.getClass() != this.getClass()) return false;
        UpdatableObject that = (UpdatableObject) obj;
        return this.id == that.id;
    }

    @Override
    public int hashCode() {
        return Objects.hash(this.id);
    }

    @Contract(pure = true)
    protected long getUpdateInterval() {
        // update every 24h
        return 86400000000000L;
    }
}
