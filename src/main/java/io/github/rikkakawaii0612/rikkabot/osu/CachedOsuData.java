package io.github.rikkakawaii0612.rikkabot.osu;

import io.github.rikkakawaii0612.rikkabot.util.FileUtil;
import io.github.rikkakawaii0612.rikkabot.util.LimitedMap;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import javax.imageio.ImageIO;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.net.URI;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Optional;

public class CachedOsuData {
    public static final Logger LOGGER = LoggerFactory.getLogger("IO/Caches");
    private static final LimitedMap<Long, BufferedImage> AVATARS = new LimitedMap<>(100);
    private static final LimitedMap<Long, BufferedImage> BEATMAP_BACKGROUNDS = new LimitedMap<>(100);

    public static BufferedImage getAvatar(User user) {
        long id = user.getId();

        Optional<BufferedImage> optional = AVATARS.cache(id, () -> {
            String str = String.valueOf(id);
            BufferedImage bufferedImage = readFromDisk("users", str);
            if (bufferedImage != null) {
                return Optional.of(bufferedImage);
            }

            try {
                String url = user.getAvatarUrl();
                BufferedImage image = ImageIO.read(URI.create(url).toURL());
                LOGGER.info("Downloaded osu!user {}'s avatar (url={})", id, url);
                writeToDisk("users", str, image);
                return Optional.of(image);
            } catch (IOException e) {
                LOGGER.error("Cannot get avatar of osu! user (id: {}): ", id, e);
                return Optional.empty();
            }
        });

        return optional.orElseGet(() -> createDefaultImage(256, 256));
    }

    public static BufferedImage getBeatmapCover(Beatmap beatmap) {
        Beatmapset beatmapset = beatmap.getBeatmapset();
        if (beatmapset == null) {
            LOGGER.error("Cannot get beatmapset of beatmap (id={}) while trying to get cover", beatmap.getId());
            return createDefaultImage(900, 250);
        }

        long id = beatmap.getBeatmapset().getId();

        Optional<BufferedImage> optional =  BEATMAP_BACKGROUNDS.cache(id, () -> {
            String str = String.valueOf(id);
            BufferedImage bufferedImage = readFromDisk("beatmaps", str);
            if (bufferedImage != null) {
                return Optional.of(bufferedImage);
            }

            try {
                String url = beatmap.getCoverUrl();
                BufferedImage image = ImageIO.read(URI.create(url).toURL());
                LOGGER.info("Downloaded cover of beatmapset (id={}) (url={})", id, url);
                writeToDisk("beatmaps", str, image);
                return Optional.of(image);
            } catch (IOException e) {
                LOGGER.error("Cannot get cover of beatmapset (id={}): ", id, e);
                return Optional.empty();
            }
        });

        return optional.orElseGet(() -> createDefaultImage(900, 250));
    }

    private static BufferedImage createDefaultImage(int width, int height) {
        BufferedImage image = new BufferedImage(width, height, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g2d = image.createGraphics();
        g2d.setColor(Color.BLACK);
        g2d.fillRect(0, 0, width, height);
        g2d.dispose();
        return image;
    }

    private static BufferedImage readFromDisk(String path, String fileName) {
        String root = FileUtil.getRootDirectory();

        Path path1 = Paths.get(root, "caches", path);
        if (!Files.exists(path1)) {
            return null;
        }

        File file = Paths.get(root, "caches", path, fileName + ".png").toFile();
        if (!file.exists()) {
            return null;
        }

        try {
            return ImageIO.read(file);
        } catch (IOException e) {
            return null;
        }
    }

    private static void writeToDisk(String path, String fileName, BufferedImage image) {
        String root = FileUtil.getRootDirectory();

        Path path1 = Paths.get(root, "caches", path);
        if (!Files.exists(path1)) {
            try {
                Files.createDirectories(path1);
            } catch (IOException e) {
                LOGGER.error("Failed to write image to disk: ", e);
                return;
            }
        }

        try {
            ImageIO.write(image, "png", Paths.get(root, "caches", path, fileName + ".png").toFile());
        } catch (IOException e) {
            LOGGER.error("Failed to write image to disk: ", e);
        }
    }
}
