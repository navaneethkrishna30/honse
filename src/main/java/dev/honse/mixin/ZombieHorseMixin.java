package dev.honse.mixin;

import dev.honse.Honse;
import dev.honse.Luggage;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.animal.equine.AbstractHorse;
import net.minecraft.world.entity.animal.equine.ZombieHorse;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;

@Mixin(ZombieHorse.class)
abstract class ZombieHorseMixin extends AbstractHorse {
    private ZombieHorseMixin(EntityType<? extends AbstractHorse> type, Level level) {
        super(type, level);
    }

    /** Vanilla only does this for normal horses. */
    @Override
    public void hurtArmor(DamageSource source, float damage) {
        this.doHurtEquipment(source, damage, EquipmentSlot.BODY, Honse.SHOES);
    }

    @Override
    public int getInventoryColumns() {
        return Luggage.COLUMNS;
    }
}
