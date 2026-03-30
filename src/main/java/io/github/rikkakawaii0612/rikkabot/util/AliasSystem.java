package io.github.rikkakawaii0612.rikkabot.util;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.File;
import java.io.FileInputStream;
import java.io.InputStream;
import java.net.URISyntaxException;
import java.net.URL;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.*;

public class AliasSystem {
    private static final Logger LOGGER = LoggerFactory.getLogger("IO/Data");
    private static final String CONFIG = "data/aliases.json";
    private static final Map<String, Set<String>> ALIASES = new HashMap<>();

    public static Set<String> getAliases(String title) {
        if (ALIASES.containsKey(title)) {
            return ALIASES.get(title);
        }
        return new HashSet<>();
    }

    public static void loadConfig() {
        Map<String, Set<String>> map = new HashMap<>();
        int songsWithAliases = 0, totalAliases = 0;
        try (InputStream is = new FileInputStream(new File(FileUtil.getRootDirectory(), CONFIG))) {
            ObjectMapper mapper = new ObjectMapper();
            JsonNode root = mapper.readTree(is);
            for (Iterator<Map.Entry<String, JsonNode>> it = root.fields(); it.hasNext(); ) {
                Map.Entry<String, JsonNode> entry = it.next();
                String key = entry.getKey();
                JsonNode node = entry.getValue();
                if (!node.isArray()) {
                    throw new IllegalArgumentException("Failed to load alias config: '" + key + "' is not an array");
                }
                if (node.isEmpty()) {
                    continue;
                }
                songsWithAliases++;
                HashSet<String> set = new HashSet<>();
                for (JsonNode jsonNode : node) {
                    if (set.add(jsonNode.asText())) {
                        totalAliases++;
                    }
                }
                map.put(key, set);
            }
            ALIASES.clear();
            ALIASES.putAll(map);
            LOGGER.info("Loaded {} aliases of {} songs", totalAliases, songsWithAliases);
        } catch (Exception e) {
            LOGGER.error("Failed to load alias config: ", e);
        }
    }
}
