package dev.horsegear.mixin;

import com.llamalad7.mixinextras.injector.v2.WrapWithCondition;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(Mob.class)
abstract class MobMixin {
    /** Armor protects zombie horses from the sun. Without this, daylight alone would now destroy it. */
    @WrapWithCondition(method = "burnUndead", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/item/ItemStack;hurtAndBreak(ILnet/minecraft/world/entity/LivingEntity;Lnet/minecraft/world/entity/EquipmentSlot;)V"))
    private boolean horsegear$sunSparesHorseArmor(ItemStack armor, int amount, LivingEntity wearer, EquipmentSlot slot) {
        return slot != EquipmentSlot.BODY;
    }
}
