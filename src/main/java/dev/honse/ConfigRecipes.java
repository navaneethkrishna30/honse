package dev.honse;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonPrimitive;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.JsonOps;
import com.mojang.serialization.Lifecycle;
import java.util.LinkedHashMap;
import java.util.Map;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.MappedRegistry;
import net.minecraft.core.RegistrationInfo;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.crafting.Recipe;

/** Puts the recipes from the config in place of the ones in the jar. Players get them from the server. */
public final class ConfigRecipes {
    public static HolderLookup<Recipe<?>> apply(HolderLookup<Recipe<?>> loaded, HolderLookup.Provider registries) {
        Map<ResourceKey<Recipe<?>>, Recipe<?>> recipes = new LinkedHashMap<>();
        loaded.listElements().forEach(recipe -> recipes.put(recipe.key(), recipe.value()));
        Config.get().recipes.forEach((item, wanted) -> {
            String name = item.equals("netherite_horseshoe") ? "netherite_horseshoe_smithing" : item;
            ResourceKey<Recipe<?>> key = ResourceKey.create(Registries.RECIPE, Honse.id(name));
            if (!recipes.containsKey(key)) {
                return; // a datapack turned it off
            }
            if (wanted.equals(new JsonPrimitive(false))) {
                recipes.remove(key);
                return;
            }
            DataResult<Recipe<?>> recipe = wanted instanceof JsonObject object
                    ? Recipe.DIRECT_CODEC.parse(registries.createSerializationContext(JsonOps.INSTANCE), toVanilla(item, object))
                    : DataResult.error(() -> "write { ... } or false");
            recipe.ifSuccess(good -> recipes.put(key, good))
                    .ifError(error -> Config.warn("the recipe of {} has a mistake, so it stays as it was: {}", item, error.message()));
        });

        MappedRegistry<Recipe<?>> changed = new MappedRegistry<>(Registries.RECIPE, Lifecycle.stable());
        recipes.forEach((key, recipe) -> changed.register(key, recipe, RegistrationInfo.BUILT_IN));
        return changed;
    }

    private static JsonElement toVanilla(String item, JsonObject wanted) {
        JsonObject recipe = wanted.deepCopy();
        JsonObject result = new JsonObject();
        result.addProperty("id", Honse.ID + ":" + item);
        recipe.add("result", result);
        if (recipe.has("base")) {
            recipe.addProperty("type", "minecraft:smithing_transform");
        } else {
            recipe.addProperty("type", recipe.has("pattern") ? "minecraft:crafting_shaped" : "minecraft:crafting_shapeless");
            recipe.addProperty("category", "equipment");
        }
        return recipe;
    }

    private ConfigRecipes() {}
}
