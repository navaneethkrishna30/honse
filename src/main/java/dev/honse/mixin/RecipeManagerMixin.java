package dev.honse.mixin;

import com.llamalad7.mixinextras.sugar.Local;
import dev.honse.Config;
import dev.honse.ConfigRecipes;
import net.minecraft.core.HolderLookup;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeManager;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

@Mixin(RecipeManager.class)
abstract class RecipeManagerMixin {
    /**
     * The server makes a new one when a world opens and on /reload, so this is also where the config is read again.
     * The recipes are changed before the map is made, because Fabric API adds its own data while it is made.
     */
    @ModifyArg(method = "<init>", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/item/crafting/RecipeMap;create(Lnet/minecraft/core/HolderLookup;)Lnet/minecraft/world/item/crafting/RecipeMap;"))
    private static HolderLookup<Recipe<?>> honse$useConfig(HolderLookup<Recipe<?>> loaded, @Local(argsOnly = true) HolderLookup.Provider registries) {
        Config.load();
        return ConfigRecipes.apply(loaded, registries);
    }
}
