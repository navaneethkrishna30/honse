package dev.honse.mixin;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import dev.honse.Honse;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.block.PowderSnowBlock;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(PowderSnowBlock.class)
abstract class PowderSnowBlockMixin {
    /** Vanilla only asks for leather boots. */
    @ModifyReturnValue(method = "canEntityWalkOnPowderSnow", at = @At("RETURN"))
    private static boolean honse$leatherShoes(boolean original, Entity entity) {
        return original || entity instanceof LivingEntity living && living.getItemBySlot(Honse.SHOES).is(Honse.leatherHorseshoe);
    }
}
