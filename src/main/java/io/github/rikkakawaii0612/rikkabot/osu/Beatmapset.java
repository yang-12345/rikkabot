package io.github.rikkakawaii0612.rikkabot.osu;

import com.fasterxml.jackson.databind.JsonNode;
import io.github.rikkakawaii0612.rikkabot.util.LimitedMap;

import java.util.Optional;

public class Beatmapset extends UpdatableObject {
    private static final LimitedMap<Long, Beatmapset> ID_TO_BEATMAPSETS = new LimitedMap<>(2000);

    private String title;
    private String titleUnicode;
    private String artist;
    private String artistUnicode;
    private String coverUrl;

    protected Beatmapset(long id) {
        super(id);
    }

    @Override
    public String toString() {
        return this.artist + " - " + this.title;
    }

    public String getTitle() {
        this.checkUpdate();
        return this.title;
    }

    public String getTitleUnicode() {
        this.checkUpdate();
        return this.titleUnicode;
    }

    public String getArtist() {
        this.checkUpdate();
        return this.artist;
    }

    public String getArtistUnicode() {
        this.checkUpdate();
        return this.artistUnicode;
    }

    public String getCoverUrl() {
        this.checkUpdate();
        return this.coverUrl;
    }

    @Override
    public boolean update() {
        Optional<JsonNode> optional = OsuAPI.post("beatmapsets/" + this.getId());
        if (optional.isEmpty()) {
            return false;
        }

        JsonNode root = optional.get();
        this.updateFromJsonNode(root);

        return true;
    }

    public void updateFromJsonNode(JsonNode root) {
        this.title = root.get("title").asText();
        this.titleUnicode = root.get("title_unicode").asText();
        this.artist = root.get("artist").asText();
        this.artistUnicode = root.get("artist_unicode").asText();
        this.coverUrl = root.get("covers").get("cover").asText();

        this.markUpdated();
    }

    public static Optional<Beatmapset> fromId(long id) {
        return ID_TO_BEATMAPSETS.cache(id, () -> {
            Beatmapset beatmapset = new Beatmapset(id);
            return beatmapset.checkValid() ? Optional.of(beatmapset) : Optional.empty();
        });
    }
}
