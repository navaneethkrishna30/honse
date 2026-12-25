package dev.horsegear.mixin;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import dev.horsegear.HorseGear;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.animal.equine.AbstractHorse;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(AbstractHorse.class)
abstract class AbstractHorseMixin extends Animal {
    private AbstractHorseMixin(EntityType<? extends Animal> type, Level level) {
        super(type, level);
    }

    @Shadow
    public abstract boolean isTamed();

    /** Right-clicking a tamed horse with a horseshoe puts it on, the way horse armor does. */
    @Inject(method = "mobInteract", cancellable = true, at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/animal/equine/AbstractHorse;isEquippableInSlot(Lnet/minecraft/world/item/ItemStack;Lnet/minecraft/world/entity/EquipmentSlot;)Z"))
    private void horsegear$putOnShoes(Player player, InteractionHand hand, CallbackInfoReturnable<InteractionResult> result) {
        ItemStack held = player.getItemInHand(hand);
        if (this.isEquippableInSlot(held, HorseGear.SHOES) && this.getItemBySlot(HorseGear.SHOES).isEmpty()) {
            this.setItemSlotAndDropWhenKilled(HorseGear.SHOES, held.consumeAndReturn(1, player));
            result.setReturnValue(InteractionResult.SUCCESS);
        }
    }

    @ModifyReturnValue(method = "canDispenserEquipIntoSlot", at = @At("RETURN"))
    private boolean horsegear$dispenseShoes(boolean original, EquipmentSlot slot) {
        return original || slot == HorseGear.SHOES && this.isTamed();
    }
}
