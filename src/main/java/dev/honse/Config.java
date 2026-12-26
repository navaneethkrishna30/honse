package dev.honse;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import com.google.gson.JsonParser;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import net.fabricmc.loader.api.FabricLoader;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * config/honse.json5. The file in the jar has the normal values, so a missing or broken line falls back to those.
 * The mod never writes to a file that exists. Mistakes are named in the log.
 */
public final class Config {
    private static final Logger LOGGER = LoggerFactory.getLogger("Honse");
    private static final String DEFAULTS = "/honse-default.json5";

    private static volatile Config current;
    private static int columns = -1;

    public final double speedPenalty;
    public final double jumpPenalty;
    public final int whistleCooldown;
    public final int nearest;
    public final int farthest;
    public final int maxDistance;
    public final boolean ownerOnly;
    public final double wear;
    public final boolean mending;
    public final List<String> shoeEnchantments;
    public final List<String> armorEnchantments;
    /** By item name. An object, or false for no recipe. */
    public final Map<String, JsonElement> recipes;

    private Config(JsonObject own, JsonObject normal) {
        this.speedPenalty = number(own, normal, "luggage", "speed_penalty_percent", 0, 5) / 100;
        this.jumpPenalty = number(own, normal, "luggage", "jump_penalty_percent", 0, 5) / 100;
        this.whistleCooldown = (int) Math.round(number(own, normal, "whistle", "cooldown_seconds", 0, 1000) * 20);
        this.nearest = (int) number(own, normal, "whistle", "nearest", 3, 32);
        this.farthest = Math.max(this.nearest, (int) number(own, normal, "whistle", "farthest", 3, 32));
        this.maxDistance = (int) number(own, normal, "whistle", "max_distance", 0, 60_000_000);
        this.ownerOnly = flag(own, normal, "whistle", "owner_only");
        this.wear = number(own, normal, "gear", "wear_percent", 0, 100) / 100;
        this.mending = flag(own, normal, "gear", "mending_while_riding");
        this.shoeEnchantments = names(own, normal, "enchantments", "horseshoes");
        this.armorEnchantments = names(own, normal, "enchantments", "horse_armor");
        JsonObject recipes = section(normal, "recipes").deepCopy();
        section(own, "recipes").entrySet().forEach(recipe -> {
            if (recipes.has(recipe.getKey())) {
                recipes.add(recipe.getKey(), recipe.getValue());
            } else {
                LOGGER.warn("config/honse.json5: there is no recipe called {}. Possible: {}", recipe.getKey(), recipes.keySet());
            }
        });
        this.recipes = Map.copyOf(recipes.asMap());
        if (columns < 0) {
            // Horses that are already in the world can't change size
            columns = (int) number(own, normal, "luggage", "slots", 0, 15) / 3;
        }
    }

    public static Config get() {
        return current;
    }

    /** Each column has three slots. Stays the same until the game restarts. */
    public static int luggageColumns() {
        return columns;
    }

    /** At the start, whenever a world opens, and on /reload. */
    public static void load() {
        JsonObject normal;
        String text;
        try (InputStream in = Config.class.getResourceAsStream(DEFAULTS)) {
            text = new String(in.readAllBytes(), StandardCharsets.UTF_8);
            normal = JsonParser.parseString(text).getAsJsonObject();
        } catch (IOException e) {
            throw new IllegalStateException(e);
        }
        Path file = FabricLoader.getInstance().getConfigDir().resolve("honse.json5");
        JsonObject own = new JsonObject();
        try {
            if (Files.exists(file)) {
                own = JsonParser.parseString(Files.readString(file)).getAsJsonObject();
            } else {
                Files.createDirectories(file.getParent());
                Files.writeString(file, text);
            }
        } catch (IOException e) {
            LOGGER.error("Could not read or create {}. Using the normal values.", file, e);
        } catch (JsonParseException | IllegalStateException e) {
            if (current != null) {
                LOGGER.error("config/honse.json5 has a mistake, so nothing changed: {}", e.getMessage());
                return;
            }
            LOGGER.error("config/honse.json5 has a mistake, so all values are the normal ones: {}", e.getMessage());
        }
        current = new Config(own, normal);
    }

    public static void warn(String what, Object... details) {
        LOGGER.warn("config/honse.json5: " + what, details);
    }

    private static JsonObject section(JsonObject config, String name) {
        return config.get(name) instanceof JsonObject section ? section : new JsonObject();
    }

    private static double number(JsonObject own, JsonObject normal, String section, String name, double lowest, double highest) {
        double usual = section(normal, section).get(name).getAsDouble();
        JsonElement value = section(own, section).get(name);
        if (value == null) {
            return usual;
        }
        if (!value.isJsonPrimitive() || !value.getAsJsonPrimitive().isNumber()) {
            warn("{}.{} has to be a number. Using {}.", section, name, usual);
            return usual;
        }
        double number = value.getAsDouble();
        double allowed = Math.max(lowest, Math.min(highest, number));
        if (allowed != number) {
            warn("{}.{} is {}, but it has to be from {} to {}. Using {}.", section, name, number, lowest, highest, allowed);
        }
        return allowed;
    }

    private static boolean flag(JsonObject own, JsonObject normal, String section, String name) {
        boolean usual = section(normal, section).get(name).getAsBoolean();
        JsonElement value = section(own, section).get(name);
        if (value == null) {
            return usual;
        }
        if (!value.isJsonPrimitive() || !value.getAsJsonPrimitive().isBoolean()) {
            warn("{}.{} has to be true or false. Using {}.", section, name, usual);
            return usual;
        }
        return value.getAsBoolean();
    }

    private static List<String> names(JsonObject own, JsonObject normal, String section, String name) {
        JsonElement value = section(own, section).get(name);
        if (value != null && !(value instanceof JsonArray)) {
            warn("{}.{} has to be a list. Using the normal one.", section, name);
        }
        JsonArray list = value instanceof JsonArray array ? array : section(normal, section).getAsJsonArray(name);
        List<String> names = new ArrayList<>();
        for (JsonElement entry : list) {
            if (entry.isJsonPrimitive()) {
                names.add(entry.getAsString());
            }
        }
        return List.copyOf(names);
    }
}
