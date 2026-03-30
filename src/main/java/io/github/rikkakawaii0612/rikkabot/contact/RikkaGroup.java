package io.github.rikkakawaii0612.rikkabot.contact;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.databind.node.ObjectNode;
import io.github.rikkakawaii0612.rikkabot.osu.User;
import io.github.rikkakawaii0612.rikkabot.util.FileUtil;
import net.mamoe.mirai.contact.Group;
import net.mamoe.mirai.message.data.Message;
import org.jetbrains.annotations.Nullable;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;
import java.util.Optional;

public class RikkaGroup {
    private static final Logger LOGGER = LoggerFactory.getLogger("IO/Data");
    private final long id;
    private final Group group;
    private @Nullable LetterGame letterGame;
    private final Map<Long, User> membersToUsers = new HashMap<>();

    public RikkaGroup(Group group) {
        this.id = group.getId();
        this.group = group;
        this.loadAssociatedUsers();
    }

    public long getId() {
        return id;
    }

    public Group getGroup() {
        return group;
    }

    @Nullable
    public LetterGame getLetterGame() {
        return letterGame;
    }

    public void createGame(LetterGame game) {
        this.letterGame = game;
    }

    public void finishGame() {
        this.letterGame = null;
    }

    public void bindUser(long memberId, User user) {
        if (!this.group.contains(memberId)) {
            return;
        }

        this.membersToUsers.put(memberId, user);
        this.writeAssociatedUser(memberId, user.getId());
    }

    public void unbindUser(long memberId) {
        this.membersToUsers.remove(memberId);
    }

    public Optional<User> getAssociatedUser(long memberId) {
        return Optional.ofNullable(this.membersToUsers.get(memberId));
    }

    public boolean isAssociatedToUser(long memberId) {
        return this.membersToUsers.containsKey(memberId);
    }

    public void sendMessage(String message) {
        this.group.sendMessage(message);
    }

    public void sendMessage(Message message) {
        this.group.sendMessage(message);
    }

    private void loadAssociatedUsers() {
        String dir = FileUtil.getRootDirectory();

        File file = Paths.get(dir, "data", "groups", this.id + ".json").toFile();
        if (!file.exists()) {
            return;
        }

        JsonNode root;
        try {
            ObjectMapper objectMapper = new ObjectMapper();
            root = objectMapper.readTree(file);
        } catch (IOException e) {
            LOGGER.warn("Failed to read group data file (id: {}): ", this.id, e);
            return;
        }

        JsonNode jsonNode = root.get("associatedUsers");
        if (jsonNode == null) {
            LOGGER.warn("Found invalid group data (id: {}): Node 'associatedUsers' is absent", this.id);
            return;
        }

        if (!jsonNode.isObject()) {
            LOGGER.warn("Found invalid group data (id: {}): Node 'associatedUsers' is not an object", this.id);
            return;
        }

        Iterator<Map.Entry<String, JsonNode>> iterator = jsonNode.fields();
        Map.Entry<String, JsonNode> entry;
        while (iterator.hasNext()) {
            entry = iterator.next();
            JsonNode node = entry.getValue();
            if (!node.isInt()) {
                LOGGER.warn("Found invalid group data (id: {}): value is not an integer", this.id);
                continue;
            }

            long l;
            try {
                l = Long.parseLong(entry.getKey());
            } catch (NumberFormatException _) {
                LOGGER.warn("Found invalid group data (id: {}): key is not an integer", this.id);
                continue;
            }

            Optional<User> optional = User.fromId(node.longValue());
            optional.ifPresent(user -> this.membersToUsers.put(l, user));
        }
    }

    private void writeAssociatedUser(long memberId, long userId) {
        String dir = FileUtil.getRootDirectory();

        Path path = Paths.get(dir, "data", "groups");
        File file = Paths.get(dir, "data", "groups", this.id + ".json").toFile();

        ObjectNode objectNode = null;
        if (Files.exists(file.toPath())) {
            if (file.exists()) {
                try {
                    ObjectMapper objectMapper = new ObjectMapper();
                    JsonNode root = objectMapper.readTree(file);
                    JsonNode node = root.get("associatedUsers");
                    if (node.isObject()) {
                        objectNode = (ObjectNode) node;
                    }
                } catch (IOException e) {
                    LOGGER.error("Failed to save group data file during binding user: ", e);
                }
            }
        } else {
            try {
                Files.createDirectories(path);
            } catch (IOException e) {
                LOGGER.error("Failed to save group data file during binding user: ", e);
                return;
            }
        }

        ObjectMapper mapper = new ObjectMapper();
        mapper.enable(SerializationFeature.INDENT_OUTPUT);

        if (objectNode == null) {
            objectNode = mapper.createObjectNode();
        }

        objectNode.put(String.valueOf(memberId), userId);

        ObjectNode root = mapper.createObjectNode();
        root.set("associatedUsers", objectNode);

        try {
            mapper.writeValue(file, root);
        } catch (IOException e) {
            LOGGER.error("Failed to save group data file during binding user: ", e);
        }
    }
}
