package dev.honse.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import dev.honse.Config;
import java.util.Optional;
import java.util.function.Predicate;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.world.entity.ExperienceOrb;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.animal.equine.AbstractHorse;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.EnchantedItemInUse;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(ExperienceOrb.class)
abstract class ExperienceOrbMixin {
    /** Horses don't collect experience, so Mending on their gear uses what the rider picks up. */
    @WrapOperation(method = "repairPlayerItems", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/item/enchantment/EnchantmentHelper;getRandomItemWith(Lnet/minecraft/core/component/DataComponentType;Lnet/minecraft/world/entity/LivingEntity;Ljava/util/function/Predicate;)Ljava/util/Optional;"))
    private Optional<EnchantedItemInUse> honse$mendHonse(DataComponentType<?> effect, LivingEntity player, Predicate<ItemStack> filter, Operation<Optional<EnchantedItemInUse>> original) {
        Optional<EnchantedItemInUse> own = original.call(effect, player, filter);
        if (!Config.get().mending || !(player.getVehicle() instanceof AbstractHorse horse) || own.isPresent() && player.getRandom().nextBoolean()) {
            return own;
        }
        return original.call(effect, horse, filter).or(() -> own);
    }
}
