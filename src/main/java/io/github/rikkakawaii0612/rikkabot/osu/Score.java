package io.github.rikkakawaii0612.rikkabot.osu;

import com.fasterxml.jackson.databind.JsonNode;
import io.github.rikkakawaii0612.rikkabot.util.LimitedMap;

import java.util.Optional;

public class Score extends UpdatableObject {
    private static final LimitedMap<Long, Score> ID_TO_SCORES = new LimitedMap<>(2000);

    private Beatmap beatmap;
    private float accuracy;

    protected Score(long id) {
        super(id);
    }

    public Beatmap getBeatmap() {
        this.checkUpdate();
        return this.beatmap;
    }

    public float getAccuracy() {
        this.checkUpdate();
        return this.accuracy;
    }

    @Override
    public boolean update() {
        Optional<JsonNode> optional = OsuAPI.post("scores/" + this.getId());
        if (optional.isEmpty()) {
            return false;
        }

        JsonNode root = optional.get();
        this.updateFromJsonNode(root);

        return true;
    }

    public void updateFromJsonNode(JsonNode root) {
        this.accuracy = root.get("accuracy").floatValue();

        long id = root.get("beatmap_id").asLong();
        if (this.beatmap != null && this.beatmap.getId() == id) {
            return;
        }

        this.beatmap = new Beatmap(id);
        JsonNode jsonNode = root.get("beatmap");
        if (jsonNode != null) {
            this.beatmap.updateFromJsonNode(jsonNode);
        }

        this.markUpdated();
    }

    public static Optional<Score> fromId(long id) {
        return ID_TO_SCORES.cache(id, () -> {
            Score score = new Score(id);
            return score.checkValid() ? Optional.of(score) : Optional.empty();
        });
    }
}
