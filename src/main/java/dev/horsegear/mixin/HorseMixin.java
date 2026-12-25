package dev.horsegear.mixin;

import dev.horsegear.HorseGear;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.animal.equine.Horse;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

@Mixin(Horse.class)
abstract class HorseMixin {
    /** Vanilla only wears down the body armor. */
    @ModifyArg(method = "hurtArmor", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/animal/equine/Horse;doHurtEquipment(Lnet/minecraft/world/damagesource/DamageSource;F[Lnet/minecraft/world/entity/EquipmentSlot;)V"))
    private EquipmentSlot[] horsegear$wearDownShoes(EquipmentSlot[] slots) {
        return new EquipmentSlot[]{EquipmentSlot.BODY, HorseGear.SHOES};
    }
}
