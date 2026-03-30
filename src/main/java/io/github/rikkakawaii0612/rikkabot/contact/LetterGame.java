package io.github.rikkakawaii0612.rikkabot.contact;

import io.github.rikkakawaii0612.rikkabot.osu.PlayMode;
import io.github.rikkakawaii0612.rikkabot.osu.User;
import io.github.rikkakawaii0612.rikkabot.util.AliasSystem;
import io.github.rikkakawaii0612.rikkabot.osu.Beatmap;

import java.util.*;

public class LetterGame {
    private final User user;
    private final List<Beatmap> beatmaps;
    private final List<Character> openedCharacters;
    private final List<Character> implicitOpenedCharacters;
    private final List<Boolean> decrypted;
    private final boolean showArtist;
    private final boolean unicode;
    private final PlayMode mode;
    private long lastPlayedTime;

    public LetterGame(User user, List<Beatmap> beatmaps, PlayMode mode, boolean showArtist, boolean unicode) {
        this.user = user;
        this.beatmaps = beatmaps;
        this.openedCharacters = new ArrayList<>();
        this.implicitOpenedCharacters = new ArrayList<>();
        this.decrypted = new ArrayList<>();
        for (int i = 0; i < this.beatmaps.size(); i++) {
            this.decrypted.add(false);
        }
        this.lastPlayedTime = System.nanoTime();
        this.showArtist = showArtist;
        this.unicode = unicode;
        this.mode = mode;
    }

    public User getUser() {
        return this.user;
    }

    public boolean doesShowArtist() {
        return this.showArtist;
    }

    public boolean isUnicode() {
        return this.unicode;
    }

    public PlayMode getMode() {
        return this.mode;
    }

    public boolean checkTimeOut() {
        long l = System.nanoTime();
        // 10 minutes
        return l > this.lastPlayedTime + 600000000000L;
    }

    public void played() {
        this.lastPlayedTime = System.nanoTime();
    }

    public int getSongCount() {
        return this.beatmaps.size();
    }

    public boolean open(char character) {
        this.played();
        char c = Character.toLowerCase(character);
        if (character == ' ' || this.implicitOpenedCharacters.contains(c)) {
            return false;
        }
        this.openedCharacters.add(c);
        this.openedCharacters.sort(Character::compareTo);
        this.implicitOpenedCharacters.add(c);
        switch (c) {
            case 'a' -> this.implicitOpenedCharacters.addAll(List.of('あ', 'ア'));
            case 'i' -> this.implicitOpenedCharacters.addAll(List.of('い', 'イ'));
            case 'u' -> this.implicitOpenedCharacters.addAll(List.of('う', 'ウ'));
            case 'e' -> this.implicitOpenedCharacters.addAll(List.of('え', 'エ'));
            case 'o' -> this.implicitOpenedCharacters.addAll(List.of('お', 'オ'));
            case 'k' -> this.implicitOpenedCharacters.addAll(List.of('か', 'カ', 'き', 'キ', 'く', 'ク', 'け', 'ケ', 'こ', 'コ'));
            case 's' -> this.implicitOpenedCharacters.addAll(List.of('さ', 'サ', 'し', 'シ', 'す', 'ス', 'せ', 'セ', 'そ', 'ソ'));
            case 't' -> this.implicitOpenedCharacters.addAll(List.of('た', 'タ', 'ち', 'チ', 'つ', 'ツ', 'て', 'テ', 'と', 'ト'));
            case 'n' -> this.implicitOpenedCharacters.addAll(List.of('な', 'ナ', 'に', 'ニ', 'ぬ', 'ヌ', 'ね', 'ネ', 'の', 'ノ', 'ん', 'ン'));
            case 'h' -> this.implicitOpenedCharacters.addAll(List.of('は', 'ハ', 'ひ', 'ヒ', 'ふ', 'フ', 'へ', 'ヘ', 'ほ', 'ホ'));
            case 'm' -> this.implicitOpenedCharacters.addAll(List.of('ま', 'マ', 'み', 'ミ', 'む', 'ム', 'め', 'メ', 'も', 'モ'));
            case 'y' -> this.implicitOpenedCharacters.addAll(List.of('や', 'ヤ', 'ゆ', 'ユ', 'よ', 'ヨ'));
            case 'r' -> this.implicitOpenedCharacters.addAll(List.of('ら', 'ラ', 'り', 'リ', 'る', 'ル', 'れ', 'レ', 'ろ', 'ロ'));
            case 'w' -> this.implicitOpenedCharacters.addAll(List.of('わ', 'ワ', 'を', 'ヲ'));
            case 'g' -> this.implicitOpenedCharacters.addAll(List.of('が', 'ガ', 'ぎ', 'ギ', 'ʲ', 'ぐ', 'グ', 'げ', 'ゲ', 'ご', 'ゴ'));
            case 'z' -> this.implicitOpenedCharacters.addAll(List.of('ざ', 'ザ', 'じ', 'ジ', 'ʒ', 'ず', 'ズ', 'ぜ', 'ゼ', 'ぞ', 'ゾ'));
            case 'd' -> this.implicitOpenedCharacters.addAll(List.of('だ', 'ダ', 'ぢ', 'ヂ', 'ʒ', 'づ', 'ヅ', 'で', 'デ', 'ど', 'ド'));
            case 'b' -> this.implicitOpenedCharacters.addAll(List.of('ば', 'バ', 'び', 'ビ', 'ぶ', 'ブ', 'べ', 'ベ', 'ぼ', 'ボ'));
            case 'p' -> this.implicitOpenedCharacters.addAll(List.of('ぱ', 'パ', 'ぴ', 'ピ', 'ぷ', 'プ', 'ぺ', 'ペ', 'ぽ', 'ポ'));
        }
        return true;
    }

    public Beatmap getBeatmap(int index) {
        return this.beatmaps.get(index);
    }

    public List<Beatmap> getBeatmaps() {
        return this.beatmaps;
    }

    public String encrypt(String text) {
        char[] chars = text.toCharArray();
        for (int i = 0; i < chars.length; i++) {
            char c = Character.toLowerCase(chars[i]);
            if (!this.implicitOpenedCharacters.contains(c) && c != ' ') {
                chars[i] = '_';
            }
        }
        return new String(chars);
    }

    public List<Character> getOpenedCharacters() {
        return this.openedCharacters;
    }

    public boolean isDecrypted(int index) {
        return this.decrypted.get(index);
    }

    public boolean guess(int index, String text) {
        this.played();
        if (this.decrypted.get(index)) {
            return false;
        }
        String title = this.beatmaps.get(index).getTitle();
        Set<String> set = new HashSet<>(AliasSystem.getAliases(title));
        set.add(title);
        set.add(this.beatmaps.get(index).getTitleUnicode());
        for (String s : set) {
            if (matches(s, text)) {
                this.decrypted.set(index, true);
                return true;
            }
        }
        return false;
    }

    private static boolean matches(String title, String text) {
        String str = title.toLowerCase(Locale.ROOT).replaceAll(" ", "");
        char[] chars = text.toLowerCase(Locale.ROOT).replaceAll(" ", "").toCharArray();
        int matches = 0, len = str.length();
        if (chars.length > 1.5D * len) {
            return false;
        }
        for (char c : chars) {
            int j = str.indexOf(c);
            if (j == -1) continue;
            matches++;
            str = str.substring(j + 1);
        }
        return matches >= Math.min(len, 4.0D * Math.cbrt(len));
    }

    public boolean isFinished() {
        return !this.decrypted.contains(false);
    }

    public List<String> query() {
        this.played();
        List<String> list = new ArrayList<>();
        for (int i = 0; i < this.beatmaps.size(); i++) {
            Beatmap beatmap = this.beatmaps.get(i);
            if (this.decrypted.get(i)) {
                list.add(this.unicode ? (beatmap.getArtistUnicode() + " - " + beatmap.getTitleUnicode())
                        : beatmap.toString());
            } else {
                String str = this.encrypt(this.unicode ? beatmap.getTitleUnicode() : beatmap.getTitle());
                if (this.showArtist) {
                    str = this.encrypt(this.unicode ? beatmap.getArtistUnicode() : beatmap.getArtist()) + " - " + str;
                }
                list.add(str);
            }
        }
        return list;
    }

    public void decryptAll() {
        this.played();
        Collections.fill(this.decrypted, true);
    }
}
