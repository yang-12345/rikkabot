package io.github.rikkakawaii0612.rikkabot.contact;

import io.github.rikkakawaii0612.rikkabot.image.ImageUtil;
import io.github.rikkakawaii0612.rikkabot.osu.*;
import io.github.rikkakawaii0612.rikkabot.util.CommandSystem;
import net.mamoe.mirai.message.data.*;
import net.mamoe.mirai.message.data.Image;
import net.mamoe.mirai.utils.ExternalResource;

import javax.imageio.ImageIO;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.*;
import java.util.List;
import java.util.stream.Collectors;

public class BotCommands {

    public static void register(CommandSystem<GroupContext> commandSystem) {
        commandSystem.register("ping", context -> context.group().sendMessage("Rikka is here!"));
        commandSystem.register(BotCommands::commandLetter);
        commandSystem.register((context, parameters, _) -> commandOpen(context, parameters));
        commandSystem.register((context, parameters, _) -> commandGuess(context, parameters));
        commandSystem.register((context, parameters, _) -> commandAnswer(context, parameters));
        commandSystem.register("queryGame", BotCommands::commandQuery);
        commandSystem.register((context, parameters, _) -> commandBind(context, parameters));
        commandSystem.register("rikka:unbind", BotCommands::commandUnbind);
        commandSystem.register("rikka:help", BotCommands::commandHelp);
        commandSystem.register((context, parameters, _) -> commandDebugText(context, parameters));
    }

    private static void reply(RikkaGroup group, long sender, String text) {
        group.sendMessage(MessageUtils.newChain(new At(sender), new PlainText(" " + text)));
    }

    private static void sendGameInfos(LetterGame game, RikkaGroup group) {
        ByteArrayOutputStream stream = new ByteArrayOutputStream();
        try {
            ImageIO.write(ImageUtil.createLetterGameInfo(game), "png", stream);
        } catch (IOException e) {
            sendLiteralGameInfos(game, group);
            return;
        }
        try (ExternalResource externalResource = ExternalResource.create(new ByteArrayInputStream(stream.toByteArray()))) {
            Image image = group.getGroup().uploadImage(externalResource);
            group.sendMessage(image);
        } catch (IOException e) {
            sendLiteralGameInfos(game, group);
        }
    }


    private static void sendLiteralGameInfos(LetterGame game, RikkaGroup group) {
        List<String> titles = game.query();
        StringBuilder builder = new StringBuilder();
        builder.append("当前已开字母：").append(game.getOpenedCharacters()).append("\n");
        builder.append("/open <单字符> - 开字母；/guess <序号> <名称> - 猜；/ans - 全曲答案\n");
        String str = game.doesShowArtist() ? "（总是包含曲师，猜歌时无需包含）" : "（未猜出的谱面不包含曲师）";
        builder.append("当前开字母信息：").append(str).append("\n");
        for (int i = 0; i < titles.size(); i++) {
            builder.append(i < 9 ? "0" : "").append(1 + i).append(". ").append(titles.get(i)).append("\n");
        }
        group.sendMessage(builder.toString());
    }

    private static boolean checkHead(String commandHead, String[] parameters) {
        return !commandHead.equalsIgnoreCase(parameters[0]);
    }

    private static boolean commandLetter(GroupContext context, String[] parameters, String[] args) {
        if (checkHead("letter", parameters)) {
            return false;
        }

        RikkaGroup group = context.group();
        long sender = context.sender().getId();

        if (group.getLetterGame() != null) {
            reply(group, sender, "当前有正在进行的开字母游戏。");
            return true;
        }

        if (parameters.length == 1 || parameters.length >= 4) {
            reply(group, sender, "用法：/letter <BP200来源用户> [猜歌数量] (+unicode|+showArtist|+mode=<模式>)");
            return true;
        }

        int songCount = 10;
        if (parameters.length == 3) {
            try {
                songCount = Integer.parseInt(parameters[2]);
                if (songCount < 0) {
                    reply(group, sender, "猜负数首歌是什么意思啦！");
                    return true;
                } else if (songCount == 0) {
                    reply(group, sender, "那你猜什么。");
                    return true;
                } else if (songCount > 20) {
                    reply(group, sender, "一次不能猜太多首歌啦！");
                    return true;
                }
            } catch (NumberFormatException e) {
                reply(group, sender, "……啊嘞，这到底是多少首歌，Rikka不懂哦……");
                return true;
            }
        }

        String userNameParam = parameters[1];
        Optional<User> optional;

        /*
         * @s -> sender's bp
         * @<target> -> member's bp, who is in the group and being at
         * <userName|userId> -> specified osu user's bp
         */
        if (userNameParam.startsWith("@")) {
            String str = userNameParam.substring(1);

            if ("s".equalsIgnoreCase(str)) {
                if (!group.isAssociatedToUser(sender)) {
                    reply(group, sender, "你还没有绑定osu用户。可使用/rikka:bind来绑定用户。");
                    return true;
                }

                optional = group.getAssociatedUser(sender);

                if (optional.isEmpty()) {
                    reply(group, sender, "你绑定的osu用户已无效。使用/rikka:bind来再次绑定用户。");
                    return true;
                }

            } else {
                long l;
                try {
                    l = Long.parseLong(str);

                } catch (NumberFormatException _) {
                    reply(group, sender, "Rikka找不到" + str + "这个人喵……换个人试试？");
                    return true;
                }

                if (!group.isAssociatedToUser(l)) {
                    reply(group, sender, "该用户还没有绑定osu用户。");
                    return true;
                }

                optional = group.getAssociatedUser(l);

                if (optional.isEmpty()) {
                    reply(group, sender, "该用户所绑定的osu用户已无效。");
                    return true;
                }
            }

        } else {
            optional = User.fromParam(userNameParam);

            if (optional.isEmpty()) {
                reply(group, sender, "Rikka找不到" + userNameParam + "这个人喵……换个人试试？");
                return true;
            }
        }

        User user = optional.get();
        String userName = user.getName();

        boolean showArtist = false;
        boolean unicode = false;
        PlayMode mode = null;

        for (String arg : args) {
            if ("showArtist".equalsIgnoreCase(arg) || "showArtists".equalsIgnoreCase(arg)) {
                showArtist = true;
            }

            if ("unicode".equalsIgnoreCase(arg)) {
                unicode = true;
            }

            if (arg.toLowerCase(Locale.ROOT).startsWith("mode=")) {
                PlayMode playMode = PlayMode.of(arg.substring(5));
                if (playMode != null) {
                    mode = playMode;
                }
            }
        }

        if (mode == null) {
            mode = user.getDefaultMode();
        }

        List<Score> scores = new ArrayList<>(user.getBestScores(mode));
        if (scores.isEmpty()) {
            reply(group, sender, "Rikka找不到" + userName + "的最好成绩喵……换个人试试？");
            return true;
        }

        Random random = new Random();
        List<Beatmap> list = new ArrayList<>();
        for (int i = 0; i < songCount; i++) {
            int j = random.nextInt(scores.size());
            list.add(scores.get(j).getBeatmap());
            scores.remove(j);
            if (scores.isEmpty()) break;
        }
        reply(group, sender, "从" + userName
                + "在" + mode.getName() + "模式下的的最好成绩中选取了"
                + list.size() + "个谱面！");

        LetterGame newGame = new LetterGame(user, list, mode, showArtist, unicode);
        group.createGame(newGame);
        sendGameInfos(newGame, group);
        return true;
    }

    private static boolean commandOpen(GroupContext context, String[] parameters) {
        if (!parameters[0].toLowerCase(Locale.ROOT).startsWith("open")) {
            return false;
        }

        RikkaGroup group = context.group();
        long sender = context.sender().getId();
        LetterGame game = group.getLetterGame();

        if (game == null) {
            reply(group, sender, "当前没有正在进行的游戏。");
            return true;
        }

        boolean bl = false;
        String str = null;

        if ("open".equals(parameters[0])) {
            if (parameters.length == 2) {
                str = parameters[1];
            } else {
                bl = true;
            }
        } else {
            if (parameters.length > 1) {
                bl = true;
            } else {
                str = parameters[0].substring(4);
            }
        }

        if (bl) {
            reply(group, sender, "用法：/open <单字符>");
            return true;
        }

        if (str.length() == 1) {
            if (game.open(str.charAt(0))) {
                sendGameInfos(game, group);
            } else {
                group.sendMessage("字母" + str + "已经开过了。");
            }
        } else {
            reply(group, sender, "用法：/open <单字符>");
        }

        return true;
    }

    private static boolean commandGuess(GroupContext context, String[] parameters) {
        if (!parameters[0].toLowerCase(Locale.ROOT).startsWith("guess")) {
            return false;
        }

        RikkaGroup group = context.group();
        long sender = context.sender().getId();
        LetterGame game = group.getLetterGame();

        if (game == null) {
            reply(group, sender, "当前没有正在进行的游戏。");
            return true;
        }

        int index;
        String text;
        if ("guess".equals(parameters[0])) {
            if (parameters.length <= 2) {
                reply(group, sender, "用法：/guess <序号> <名称>");
                return true;
            }
            try {
                index = Integer.parseInt(parameters[1]) - 1;
            } catch (NumberFormatException e) {
                reply(group, sender, "……啊嘞，这到底第几首歌，Rikka不懂哦……");
                return true;
            }
            text = Arrays.stream(parameters).skip(2).reduce("", String::concat);
        } else {
            if (parameters.length == 1) {
                reply(group, sender, "用法：/guess <序号> <名称>");
                return true;
            }
            try {
                index = Integer.parseInt(parameters[0].substring(5)) - 1;
            } catch (NumberFormatException e) {
                reply(group, sender, "……啊嘞，这到底第几首歌，Rikka不懂哦……");
                return true;
            }
            text = Arrays.stream(parameters).skip(1).reduce("", String::concat);
        }
        if (index < 0) {
            reply(group, sender, "……啊嘞，谱面序号可都是正的哦……？");
            return true;
        }
        if (index >= game.getSongCount()) {
            reply(group, sender, "……啊嘞，没有这么多歌吧……？");
            return true;
        }
        if (game.isDecrypted(index)) {
            reply(group, sender, "这首歌已经猜出来了哦。");
            return true;
        }
        if (game.guess(index, text)) {
            Beatmap beatmap = game.getBeatmap(index);
            reply(group, sender, "猜中谱面：" + (game.isUnicode() ?
                    (beatmap.getArtistUnicode() + " - " + beatmap.getTitleUnicode()) : beatmap.toString()));
            sendGameInfos(game, group);
            if (game.isFinished()) {
                group.sendMessage("所有谱面均已猜中，开字母游戏已结束。");
                group.finishGame();
            }
        } else {
            reply(group, sender, "唔，不是这个谱面哦……是不是写错了呢");
        }
        return true;
    }

    private static void commandQuery(GroupContext context) {
        RikkaGroup group = context.group();
        LetterGame game = group.getLetterGame();

        if (game == null) {
            reply(group, context.sender().getId(), "当前没有正在进行的游戏。");
            return;
        }
        sendGameInfos(game, group);

    }

    private static boolean commandAnswer(GroupContext context, String[] parameters) {
        if (checkHead("answer", parameters) && checkHead("ans", parameters)) {
            return false;
        }

        RikkaGroup group = context.group();
        LetterGame game = group.getLetterGame();

        if (game == null) {
            reply(group, context.sender().getId(), "当前没有正在进行的游戏。");
            return true;
        }

        game.decryptAll();
        group.sendMessage("唔，已经尽力了吗，那揭晓答案了哦——");
        sendGameInfos(game, group);
        group.sendMessage("开字母游戏已结束。");
        group.finishGame();

        return true;
    }

    private static boolean commandBind(GroupContext context, String[] parameters) {
        if (checkHead("rikka:bind", parameters)) {
            return false;
        }

        RikkaGroup group = context.group();
        long id = context.sender().getId();

        if (parameters.length != 2) {
            reply(group, id, "用法：/bind <用户名|用户ID>");
            return true;
        }

        String userNameParam = parameters[1];
        Optional<User> optional = User.fromParam(userNameParam);
        if (optional.isEmpty()) {
            reply(group, id, "Rikka找不到" + userNameParam + "这个人喵……是不是输错了？");
            return true;
        }

        User user = optional.get();
        group.bindUser(id, user);
        reply(group, id, "成功绑定osu用户" + user.getName()
                + " (" + user.getId() + ")！可使用/rikka:unbind进行解绑。");

        return true;
    }

    private static void commandUnbind(GroupContext context) {
        RikkaGroup group = context.group();
        long id = context.sender().getId();

        Optional<User> optional = group.getAssociatedUser(id);
        if (optional.isEmpty()) {
            reply(group, id, "你还没有绑定osu用户呢！可使用/rikka:bind进行绑定。");
            return;
        }

        group.unbindUser(id);
        User user = optional.get();
        reply(group, id, "已解绑osu用户" + user.getName()
                + " (" + user.getId() + ")！可使用/rikka:bind再次绑定。");
    }

    private static void commandHelp(GroupContext context) {
        reply(context.group(), context.sender().getId(),
                """
                        /rikka:help - 查看RikkaBot使用帮助
                        /rikka:bind <用户名|用户ID> - 绑定osu用户
                        /rikka:unbind - 解绑osu用户
                        /letter <BP200来源用户> [猜歌数量] - 开字母游戏
                         - 可选参数：+showArtist 显示曲师；+unicode 显示Unicode字符；+mode=<mode> 设置游戏模式
                         - 可以@人；用@s表示自己
                        /queryGame - 查看当前开字母游戏信息
                        /open <单字符> - 开单个字符
                        /guess <序号> <名称> - 猜歌曲
                        /ans - 查看答案并结束开字母游戏
                        """);
    }

    private static boolean commandDebugText(GroupContext context, String[] parameters) {
        if (checkHead("rikka:debug:text", parameters)) {
            return false;
        }

        RikkaGroup group = context.group();
        long id = context.sender().getId();

        if (parameters.length < 6) {
            reply(group, id, "Usage: /rikka:debug:text <maxFontSize> <minFontSize> <width> <height> <text>");
            return true;
        }

        int max, min, w, h;

        try {
            max = Integer.parseInt(parameters[1]);
            min = Integer.parseInt(parameters[2]);
            w = Integer.parseInt(parameters[3]);
            h = Integer.parseInt(parameters[4]);
        } catch (NumberFormatException _) {
            reply(group, id, "Invalid param: not an integer");
            return true;
        }

        if (max <= 0 || min <= 0 || w <= 0 || h <= 0) {
            reply(group, id, "Invalid param: must be positive");
            return true;
        }

        String s = Arrays.stream(parameters).skip(5).collect(Collectors.joining());
        BufferedImage bufferedImage = ImageUtil.renderText(s, max, min, w, h, Color.WHITE).result();

        ByteArrayOutputStream stream = new ByteArrayOutputStream();
        try {
            ImageIO.write(bufferedImage, "png", stream);
        } catch (IOException _) {
            reply(group, id, "Failed to upload image.");
            return true;
        }

        try (ExternalResource externalResource = ExternalResource.create(new ByteArrayInputStream(stream.toByteArray()))) {
            Image image = group.getGroup().uploadImage(externalResource);
            group.sendMessage(image);
        } catch (IOException _) {
            reply(group, id, "Failed to upload image.");
        }

        return true;
    }
}
