package io.github.rikkakawaii0612.rikkabot.image;

import io.github.rikkakawaii0612.rikkabot.contact.LetterGame;
import io.github.rikkakawaii0612.rikkabot.osu.Beatmap;
import io.github.rikkakawaii0612.rikkabot.osu.CachedOsuData;
import io.github.rikkakawaii0612.rikkabot.osu.PlayMode;
import io.github.rikkakawaii0612.rikkabot.osu.User;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import javax.imageio.ImageIO;
import java.awt.*;
import java.awt.font.FontRenderContext;
import java.awt.geom.Rectangle2D;
import java.awt.geom.RoundRectangle2D;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.util.Objects;

public class ImageUtil {
    public static final Logger LOGGER = LoggerFactory.getLogger("IO/Image");
    private static final Color BEATMAP_BACKGROUND = new Color(50, 48, 44);
    private static final Color BACKGROUND = new Color(68, 60, 54);
    private static final Color INDEX_TAG = new Color(96, 96, 216);
    private static final Color ENCRYPTED = new Color(14, 12, 12);
    private static final String HEAD_IMAGE_PATH = "assets/head.png";
    private static final Image HEAD_IMAGE;

    private static final BufferedImage TEMP = new BufferedImage(1, 1, BufferedImage.TYPE_INT_ARGB);

    static {
        Image image;
        try {
            image = ImageIO.read(Objects.requireNonNull(Thread.currentThread().getContextClassLoader().getResource(HEAD_IMAGE_PATH)));
        } catch (IOException | NullPointerException e) {
            image = new BufferedImage(1920, 260, BufferedImage.TYPE_INT_ARGB);
            LOGGER.error("Cannot read head image for letter game: ", e);
        }
        HEAD_IMAGE = image;
    }

    public static BufferedImage createLetterGameInfo(LetterGame game) {
        int count = game.getSongCount();
        int height = 300 + (count + 1) / 2 * 150;

        BufferedImage result = new BufferedImage(1920, height, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = result.createGraphics();
        g.setRenderingHint(RenderingHints.KEY_RENDERING,
                RenderingHints.VALUE_RENDER_QUALITY);
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                RenderingHints.VALUE_ANTIALIAS_ON);

        g.drawImage(HEAD_IMAGE, 0, 0, null);
        g.setColor(BACKGROUND);
        g.fill(new RoundRectangle2D.Double(0.0D, 220.0D, 1920, height, 40.0D, 40.0D));

        g.drawImage(createUserInfo(game.getUser(), game.getMode()), 40, 40, null);

        //g.setFont(new Font("Consolas", Font.BOLD, 28));
        //g.setColor(Color.WHITE);
        //g.drawString("Mode: " + game.getMode().getName() + "  Opened Characters: " + game.getOpenedCharacters(), 35, 257);
        g.drawImage(renderText("Mode: " + game.getMode().getName() + "  Opened Characters: " + game.getOpenedCharacters(),
                28, 28, 1850, 60, Color.WHITE).result,
                35, 222, null);

        for (int i = 0; i < count; i++) {
            Image image = createGameBeatmapInfo(game, i);
            g.drawImage(image, 32 + (i % 2) * 950, 281 + (i / 2) * 150, null);
        }

        g.dispose();

        return result;
    }

    private static BufferedImage createGameBeatmapInfo(LetterGame game, int index) {
        BufferedImage cover;

        Beatmap beatmap = game.getBeatmap(index);
        boolean decrypted = game.isDecrypted(index);

        if (decrypted) {
            cover = CachedOsuData.getBeatmapCover(beatmap);
        } else {
            cover = new BufferedImage(900, 250, BufferedImage.TYPE_INT_ARGB);
            Graphics2D g = cover.createGraphics();
            g.setColor(ENCRYPTED);
            g.fillRect(0, 0, 900, 250);
        }

        // 2. 创建画布（如果背景尺寸需要统一，可先缩放）
        int width = 900;
        int height = 120;
        BufferedImage result = new BufferedImage(width, height, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = result.createGraphics();
        g.setRenderingHint(RenderingHints.KEY_RENDERING,
                RenderingHints.VALUE_RENDER_QUALITY);
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                RenderingHints.VALUE_ANTIALIAS_ON);

        // 3. 绘制背景
        BufferedImage background = new BufferedImage(width, height, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g2d = background.createGraphics();
        g2d.setRenderingHint(RenderingHints.KEY_RENDERING,
                RenderingHints.VALUE_RENDER_QUALITY);
        g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                RenderingHints.VALUE_ANTIALIAS_ON);

        g2d.setColor(BEATMAP_BACKGROUND);
        g2d.fill(new RoundRectangle2D.Double(0.0D, 0.0D, width, height, 40.0D, 40.0D));
        int y = (height - cover.getHeight()) / 2;
        g2d.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_IN, 1.0F));
        g2d.drawImage(cover, (width - cover.getWidth()) / 2, y, null);
        g2d.dispose();

        Composite composite = g.getComposite();
        g.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 0.15F));
        g.drawImage(background, 0, 0, null);
        g.setComposite(composite);

        g.drawImage(createCorner(
                subimage(cover.getScaledInstance(396, 110, Image.SCALE_AREA_AVERAGING),
                        108, 0, 170, 110),
                        30.0D),
                10, 5, null);

        g.setColor(INDEX_TAG);
        g.fill(new RoundRectangle2D.Double(17.0D, 11.0D, index < 9 ? 40.0D : 50.0D, 20.0D, 20.0D, 20.0D));

        // 4. 设置文字样式
        g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING,
                RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

        // 5. 绘制文字（示例坐标）
        g.setColor(Color.WHITE);
        g.setFont(new Font("Consolas", Font.BOLD, 18));
        g.drawString("#" + (1 + index), 27, 27);

        boolean unicode = game.isUnicode();
        String str1 = unicode ? beatmap.getTitleUnicode() : beatmap.getTitle();
        String str2 = unicode ? beatmap.getArtistUnicode() : beatmap.getArtist();
        String title = decrypted ? str1 : game.encrypt(str1);
        String artist = decrypted ? str2 : game.doesShowArtist() ? game.encrypt(str2) : "???";

//        boolean longTitle = title.length() > 38;
//        Font font = new Font("Consolas", Font.BOLD, title.length() > 28 ? 32 : 42);
//        g.setFont(font);
//        int i = Math.min(38, title.length());
//        g.drawString(longTitle ? title.substring(0, i) : title, 195, longTitle ? 35 : 48);
//        if (longTitle) {
//            g.drawString(title.length() <= 76 ? title.substring(i) : title.substring(i, 74) + "...", 195, 68);
//        }
//
//        g.setColor(Color.GRAY);
//        g.setFont(new Font("Consolas", Font.BOLD, longTitle ? 28 : 32));
//        g.drawString(artist, 195, longTitle ? 100 : 92);

        RenderedText renderedText = renderText(title, 48, 32, 690, 80, Color.WHITE);
        g.drawImage(renderedText.result, 195, 5, null);
        g.drawImage(renderText(artist, 32, 24, 688, 120 - (80 + renderedText.height) / 2, Color.LIGHT_GRAY).result,
                198, (80 + renderedText.height) / 2, null);
        // 6. 释放资源并保存
        g.dispose();

        return result;
    }

    private static BufferedImage createUserInfo(User user, PlayMode mode) {
        Font font = new Font("Consolas", Font.BOLD, 40);
        Font font2 = new Font("Consolas", Font.BOLD, 32);
        String userName = user.getName();
        String pp = String.format("%.1fpp", user.getPerformancePoints(mode));

        FontRenderContext fontRenderContext = TEMP.createGraphics().getFontRenderContext();
        double w = Math.max(
                font.getStringBounds(userName, fontRenderContext).getWidth(),
                font2.getStringBounds(pp, fontRenderContext).getWidth());
        int width = (int) Math.max(180.0D, 180.0D + w);
        int height = 140;

        BufferedImage result = new BufferedImage(width, height, BufferedImage.TYPE_INT_ARGB);

        Graphics2D g = result.createGraphics();
        g.setRenderingHint(RenderingHints.KEY_RENDERING,
                RenderingHints.VALUE_RENDER_QUALITY);
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                RenderingHints.VALUE_ANTIALIAS_ON);

        g.setColor(BACKGROUND);
        g.fill(new RoundRectangle2D.Double(0.0D, 0.0D, width, height, 40.0D, 40.0D));

        BufferedImage avatar = CachedOsuData.getAvatar(user);

        BufferedImage background = new BufferedImage(width, height, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g2d = background.createGraphics();
        g2d.setRenderingHint(RenderingHints.KEY_RENDERING,
                RenderingHints.VALUE_RENDER_QUALITY);
        g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                RenderingHints.VALUE_ANTIALIAS_ON);

        g2d.setColor(BACKGROUND);
        g2d.fill(new RoundRectangle2D.Double(0.0D, 0.0D, width, height, 40.0D, 40.0D));
        g2d.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_IN, 1.0F));
        g2d.drawImage(avatar.getScaledInstance(width, width, Image.SCALE_AREA_AVERAGING),
                0, (height - width) / 2, null);
        g2d.dispose();

        Composite composite = g.getComposite();
        g.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 0.1F));
        g.drawImage(background, 0, 0, null);
        g.setComposite(composite);

        g.drawImage(createCorner(avatar.getScaledInstance(110, 110, Image.SCALE_AREA_AVERAGING), 30.0D),
                15, 15, null);

        g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING,
                RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

        g.setColor(Color.WHITE);
        g.setFont(font);
        g.drawString(user.getName(), 140, 56);
        g.setFont(font2);
        g.drawString(pp, 140, 108);

        return result;
    }

    public static BufferedImage createBeatmapInfo(Beatmap beatmap) {
        int width = 1920;
        int height = 1080;

        BufferedImage result = new BufferedImage(width, height, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = result.createGraphics();
        g.setRenderingHint(RenderingHints.KEY_RENDERING,
                RenderingHints.VALUE_RENDER_QUALITY);
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                RenderingHints.VALUE_ANTIALIAS_ON);

        g.drawImage(HEAD_IMAGE, 0, 0, null);
        g.setColor(BACKGROUND);
        g.fill(new RoundRectangle2D.Double(0.0D, 220.0D, 1920, height, 40.0D, 40.0D));

        return result;
    }

    private static BufferedImage createCorner(Image image, double corner) {
        int w = image.getWidth(null), h = image.getHeight(null);
        BufferedImage bufferedImage = new BufferedImage(w, h, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = bufferedImage.createGraphics();

        g.setRenderingHint(RenderingHints.KEY_RENDERING,
                RenderingHints.VALUE_RENDER_QUALITY);
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                RenderingHints.VALUE_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_INTERPOLATION,
                RenderingHints.VALUE_INTERPOLATION_BILINEAR);

        g.fill(new RoundRectangle2D.Double(0.0D, 0.0D, w, h, corner, corner));
        g.setComposite(AlphaComposite.SrcIn);
        g.drawImage(image, 0, 0, null);
        g.dispose();

        return bufferedImage;
    }

    private static BufferedImage subimage(Image image, int x, int y, int width, int height) {
        BufferedImage bufferedImage = new BufferedImage(width, height, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = bufferedImage.createGraphics();
        g.drawImage(image, -x, -y, null);
        g.dispose();

        return bufferedImage;
    }

    public static RenderedText renderText(String text, int maxFontSize, int minFontSize, int width, int height, Color color) {
        BufferedImage image = new BufferedImage(width, height, BufferedImage.TYPE_INT_ARGB);
        if (maxFontSize < minFontSize || minFontSize <= 6) {
            return new RenderedText(image, 0, 0);
        }

        Graphics2D g = image.createGraphics();
        FontRenderContext context = g.getFontRenderContext();
        g.setRenderingHint(RenderingHints.KEY_RENDERING,
                RenderingHints.VALUE_RENDER_QUALITY);
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                RenderingHints.VALUE_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING,
                RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        g.setColor(color);

        char[] arr = text.toCharArray();
        int fontSize = maxFontSize;
        double h = 0;
        Font en = null, cn = null;
        boolean outOfRange = true;
        for (; fontSize >= minFontSize; fontSize--) {
            en = new Font("Consolas", Font.BOLD, fontSize);
            cn = new Font("等线", Font.BOLD, fontSize - 6);
            double w = 0;
            double lines = 1;
            for (char c : arr) {
                double d = en.canDisplay(c) ? en.getStringBounds(String.valueOf(c), context).getWidth()
                        : cn.getStringBounds(String.valueOf(c), context).getWidth();
                if (w + d > width) {
                    w = d;
                    lines++;
                } else {
                    w += d;
                }
            }

            h = -5 + Math.max(en.getMaxCharBounds(context).getHeight(), cn.getMaxCharBounds(context).getHeight());
            if (lines * h <= height) {
                outOfRange = false;
                break;
            }
        }

        Font underline = en.deriveFont(en.getSize2D() - 4.0F);
        double w = 0, lines = 0;
        double dotWidth = en.getStringBounds(".", context).getWidth();
        double d = width - 3.0D * dotWidth;
        int limitLines = height / (int) h - 1;

        double resultWidth = 0;

        for (char c : arr) {
            boolean bl = en.canDisplay(c);
            Rectangle2D rec = bl ? en.getStringBounds(String.valueOf(c), context)
                    : cn.getStringBounds(String.valueOf(c), context);
            double e = rec.getWidth();
            if (outOfRange && lines == limitLines && w + e > d) {
                Rectangle2D rectangle2D = en.getStringBounds("...", context);
                g.setFont(en);
                g.drawString("...", (int) w, (int) (lines * h - rectangle2D.getY()));
                break;
            }

            if (c != '_') {
                g.setFont(bl ? en : cn);
                if (w + e > width) {
                    lines++;
                    g.drawString(String.valueOf(c), 0, (int) (lines * h - rec.getY()));
                    w = e;
                } else {
                    g.drawString(String.valueOf(c), (int) w, (int) (lines * h - rec.getY()));
                    w += e;
                }
            } else {
                g.setFont(underline);
                double f = underline.getStringBounds("_", context).getWidth();
                int i = (int) ((rec.getWidth() - f) / 2.0D);
                if (w + e > width) {
                    lines++;
                    g.drawString("_", i, -7 + (int) (lines * h - rec.getY()));
                    w = e;
                } else {
                    g.drawString("_", (int) w + i, -7 + (int) (lines * h - rec.getY()));
                    w += e;
                    resultWidth = Math.max(w, resultWidth);
                }
            }
        }

        g.dispose();

        BufferedImage result = new BufferedImage(width, height, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g2d = result.createGraphics();
        int resultHeight = (int) (h * (1 + lines));
        g2d.drawImage(image, 0, (height - resultHeight) / 2, null);
        g2d.dispose();

        return new RenderedText(result, (int) resultWidth, resultHeight);
    }

    public record RenderedText(BufferedImage result, int width, int height) {
    }
}
