package io.github.rikkakawaii0612.rikkabot.osu;

import com.fasterxml.jackson.databind.JsonNode;
import io.github.rikkakawaii0612.rikkabot.util.LimitedMap;

import java.util.Optional;

public class Beatmap extends UpdatableObject {
    private static final LimitedMap<Long, Beatmap> ID_TO_BEATMAPS = new LimitedMap<>(2000);

    private Beatmapset beatmapset;
    private float difficultyRating;
    private String version;

    protected Beatmap(long id) {
        super(id);
    }

    @Override
    public String toString() {
        return this.beatmapset.getArtist() + " - " + this.beatmapset.getTitle();
    }

    public String getTitle() {
        return this.beatmapset.getTitle();
    }

    public String getTitleUnicode() {
        return this.beatmapset.getTitleUnicode();
    }

    public String getArtist() {
        return this.beatmapset.getArtist();
    }

    public String getArtistUnicode() {
        return this.beatmapset.getArtistUnicode();
    }

    public String getCoverUrl() {
        return this.beatmapset.getCoverUrl();
    }

    public Beatmapset getBeatmapset() {
        this.checkUpdate();
        return this.beatmapset;
    }

    public float getDifficultyRating() {
        this.checkUpdate();
        return this.difficultyRating;
    }

    public String getVersion() {
        this.checkUpdate();
        return this.version;
    }

    @Override
    public boolean update() {
        Optional<JsonNode> optional = OsuAPI.post("beatmaps/lookup?id=" + this.getId());
        if (optional.isEmpty()) {
            return false;
        }

        JsonNode root = optional.get();
        this.updateFromJsonNode(root);

        return true;
    }

    public void updateFromJsonNode(JsonNode root) {
        this.difficultyRating = root.get("difficulty_rating").asInt();
        this.version = root.get("version").asText();

        this.difficultyRating = root.get("difficulty_rating").asInt();
        this.version = root.get("version").asText();

        long id = root.get("beatmapset_id").asLong();
        if (this.beatmapset != null && this.beatmapset.getId() == id) {
            return; // Beatmapset should be updated itself
        }

        this.beatmapset = new Beatmapset(id);

        JsonNode jsonNode = root.get("beatmapset");
        if (jsonNode != null) {
            this.beatmapset.updateFromJsonNode(jsonNode);
        }

        this.markUpdated();
    }

    public static Optional<Beatmap> fromId(long id) {
        return ID_TO_BEATMAPS.cache(id, () -> {
            Beatmap beatmap = new Beatmap(id);
            return beatmap.checkValid() ? Optional.of(beatmap) : Optional.empty();
        });
    }
}
