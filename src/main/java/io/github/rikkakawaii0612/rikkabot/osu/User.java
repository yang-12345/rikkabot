package io.github.rikkakawaii0612.rikkabot.osu;

import com.fasterxml.jackson.databind.JsonNode;
import io.github.rikkakawaii0612.rikkabot.util.LimitedMap;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.*;

/**
 * An osu! user.
 */
public class User extends UpdatableObject {
    private static final Logger LOGGER = LoggerFactory.getLogger("OsuAPI");

    private static final LimitedMap<Long, User> ID_TO_USERS = new LimitedMap<>(1000);

    private String name;
    private String avatarUrl;
    private PlayMode defaultMode;
    private final Map<PlayMode, Statistics> modeInfos;

    protected User(long id) {
        super(id);
        this.modeInfos = new EnumMap<>(PlayMode.class);
    }

    public String getName() {
        return name;
    }

    public String getAvatarUrl() {
        return avatarUrl;
    }

    public PlayMode getDefaultMode() {
        return defaultMode;
    }

    public double getPerformancePoints() {
        return this.getPerformancePoints(this.getDefaultMode());
    }

    public double getPerformancePoints(PlayMode mode) {
        if (!this.modeInfos.containsKey(mode)) {
            this.modeInfos.put(mode, new Statistics(mode));
        }
        return this.modeInfos.get(mode).getPerformancePoints();
    }

    public List<Score> getBestScores(PlayMode mode) {
        if (!this.modeInfos.containsKey(mode)) {
            this.modeInfos.put(mode, new Statistics(mode));
        }
        return this.modeInfos.get(mode).getBestScores();
    }

    @Override
    public String toString() {
        return this.getName() + "(" + this.getId() + ")";
    }

    @Override
    public boolean update() {
        Optional<JsonNode> optional = OsuAPI.post("users/" + this.getId());
        if (optional.isEmpty()) {
            return false;
        }

        JsonNode root = optional.get();

        this.name = root.get("username").asText();
        this.avatarUrl = root.get("avatar_url").asText();
        this.defaultMode = PlayMode.of(root.get("playmode").asText());
        return true;
    }

    public static Optional<User> fromId(long id) {
        return ID_TO_USERS.cache(id, () -> {
            User user = new User(id);
            return user.checkValid() ? Optional.of(user) : Optional.empty();
        });
    }

    public static Optional<User> fromName(String username) {
        for (User user : ID_TO_USERS.values()) {
            if (username.equalsIgnoreCase(user.getName())) {
                return Optional.of(user);
            }
        }

        Optional<JsonNode> optional = OsuAPI.post("users/" + username);
        if (optional.isEmpty()) {
            return Optional.empty();
        }

        JsonNode root = optional.get();
        long id = root.get("id").asLong();
        User user = new User(id);

        user.name = root.get("username").asText();
        user.avatarUrl = root.get("avatar_url").asText();
        user.defaultMode = PlayMode.of(root.get("playmode").asText());
        user.markUpdated();

        return ID_TO_USERS.cache(id, () -> Optional.of(user));
    }

    public static Optional<User> fromParam(String param) {
        try {
            return fromId(Integer.parseInt(param));
        } catch (NumberFormatException _) {
            return fromName(param);
        }
    }

    class Statistics extends UpdatableObject {
        final PlayMode mode;
        private double performancePoints;
        private final List<Score> bestScores;

        Statistics(PlayMode mode) {
            super(mode.ordinal());
            this.mode = mode;
            this.bestScores = new ArrayList<>();
        }

        double getPerformancePoints() {
            this.checkUpdate();
            return this.performancePoints;
        }

        List<Score> getBestScores() {
            this.checkUpdate();
            return this.bestScores;
        }

        @Override
        public boolean update() {
            this.updateUserInformation();
            this.updateBestScores();
            return true;
        }

        private void updateUserInformation() {
            Optional<JsonNode> optional = OsuAPI.post("users/" + User.this.getId() + "/" + this.mode.getName());
            if (optional.isEmpty()) {
                LOGGER.warn("Found non-json response body while updating osu!user {}'s information in {} mode",
                        User.this.getId(), this.mode.getName());
                return;
            }

            JsonNode root = optional.get();
            JsonNode stats = root.get("statistics");
            if (stats != null) {
                this.performancePoints = stats.get("pp").asDouble();
            }
        }

        private void updateBestScores() {
            long userid = User.this.getId();

            Optional<JsonNode> optional1 = OsuAPI.post(String.format("users/%d/scores/best?mode=%s&limit=100&offset=0",
                    userid, this.mode.getName()));
            Optional<JsonNode> optional2 = OsuAPI.post(String.format("users/%d/scores/best?mode=%s&limit=100&offset=100",
                    userid, this.mode.getName()));

            if (optional1.isEmpty() || optional2.isEmpty()) {
                LOGGER.warn("Found non-json response body while updating osu!user {}'s best scores in {} mode",
                        userid, this.mode.getName());
                return;
            }

            JsonNode node1 = optional1.get();
            JsonNode node2 = optional2.get();
            if (!node1.isArray() || !node2.isArray()) {
                LOGGER.warn("Found non-array response body while updating osu!user {}'s best scores in {} mode",
                        userid, this.mode.getName());
                return;
            }

            List<JsonNode> list = new ArrayList<>();
            node1.forEach(list::add);
            node2.forEach(list::add);

            List<Score> scores = new ArrayList<>();
            for (JsonNode jsonNode : list) {
                long id = jsonNode.get("id").asLong();
                Score score = new Score(id);
                scores.add(score);
            }

            this.bestScores.clear();
            this.bestScores.addAll(scores);
        }
    }
}
