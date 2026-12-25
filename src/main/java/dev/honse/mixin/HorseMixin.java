package dev.honse.mixin;

import dev.honse.Honse;
import dev.honse.Luggage;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.animal.equine.AbstractHorse;
import net.minecraft.world.entity.animal.equine.Horse;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

@Mixin(Horse.class)
abstract class HorseMixin extends AbstractHorse {
    private HorseMixin(EntityType<? extends AbstractHorse> type, Level level) {
        super(type, level);
    }

    /** Vanilla only wears down the body armor. */
    @ModifyArg(method = "hurtArmor", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/animal/equine/Horse;doHurtEquipment(Lnet/minecraft/world/damagesource/DamageSource;F[Lnet/minecraft/world/entity/EquipmentSlot;)V"))
    private EquipmentSlot[] honse$wearDownShoes(EquipmentSlot[] slots) {
        return new EquipmentSlot[]{EquipmentSlot.BODY, Honse.SHOES};
    }

    @Override
    public int getInventoryColumns() {
        return Luggage.COLUMNS;
    }
}
