package dev.honse.mixin;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import dev.honse.Honse;
import dev.honse.Luggage;
import dev.honse.whistle.WhistleItem;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.ItemStackWithSlot;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.animal.equine.AbstractHorse;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(AbstractHorse.class)
abstract class AbstractHorseMixin extends Animal {
    private AbstractHorseMixin(EntityType<? extends Animal> type, Level level) {
        super(type, level);
    }

    @Shadow
    protected SimpleContainer inventory;

    /** Items from slots that the config took away. Kept for when it gives them back. */
    @Unique
    private final List<ItemStackWithSlot> honse$stored = new ArrayList<>();

    @Shadow
    public abstract boolean isTamed();

    /** Right-clicking a tamed horse with a horseshoe puts it on, the way horse armor does. */
    @Inject(method = "mobInteract", cancellable = true, at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/animal/equine/AbstractHorse;isEquippableInSlot(Lnet/minecraft/world/item/ItemStack;Lnet/minecraft/world/entity/EquipmentSlot;)Z"))
    private void honse$putOnShoes(Player player, InteractionHand hand, CallbackInfoReturnable<InteractionResult> result) {
        ItemStack held = player.getItemInHand(hand);
        if (this.isEquippableInSlot(held, Honse.SHOES) && this.getItemBySlot(Honse.SHOES).isEmpty()) {
            this.setItemSlotAndDropWhenKilled(Honse.SHOES, held.consumeAndReturn(1, player));
            result.setReturnValue(InteractionResult.SUCCESS);
        }
    }

    @Inject(method = "mobInteract", at = @At("HEAD"), cancellable = true)
    private void honse$linkWhistle(Player player, InteractionHand hand, CallbackInfoReturnable<InteractionResult> result) {
        InteractionResult linked = WhistleItem.relink(player, (AbstractHorse) (Object) this, hand);
        if (linked != InteractionResult.PASS) {
            result.setReturnValue(linked);
        }
    }

    @ModifyReturnValue(method = "canDispenserEquipIntoSlot", at = @At("RETURN"))
    private boolean honse$dispenseShoes(boolean original, EquipmentSlot slot) {
        return original || slot == Honse.SHOES && this.isTamed();
    }

    @Inject(method = "addAdditionalSaveData", at = @At("TAIL"))
    private void honse$saveLuggage(ValueOutput output, CallbackInfo info) {
        if (Luggage.canCarry((AbstractHorse) (Object) this) && !(this.inventory.isEmpty() && this.honse$stored.isEmpty())) {
            ValueOutput.TypedOutputList<ItemStackWithSlot> items = output.list(Luggage.SAVED_AS, ItemStackWithSlot.CODEC);
            for (int slot = 0; slot < this.inventory.getContainerSize(); slot++) {
                if (!this.inventory.getItem(slot).isEmpty()) {
                    items.add(new ItemStackWithSlot(slot, this.inventory.getItem(slot)));
                }
            }
            this.honse$stored.forEach(items::add);
        }
    }

    @Inject(method = "readAdditionalSaveData", at = @At("TAIL"))
    private void honse$loadLuggage(ValueInput input, CallbackInfo info) {
        if (Luggage.canCarry((AbstractHorse) (Object) this)) {
            this.inventory.clearContent();
            this.honse$stored.clear();
            for (ItemStackWithSlot item : input.listOrEmpty(Luggage.SAVED_AS, ItemStackWithSlot.CODEC)) {
                if (item.isValidInContainer(this.inventory.getContainerSize())) {
                    this.inventory.setItem(item.slot(), item.stack());
                } else {
                    this.honse$stored.add(item);
                }
            }
            Luggage.weighDown((AbstractHorse) (Object) this, this.inventory);
        }
    }

    @Inject(method = "dropEquipment", at = @At("TAIL"))
    private void honse$dropStored(ServerLevel level, CallbackInfo info) {
        this.honse$stored.forEach(item -> this.spawnAtLocation(level, item.stack()));
        this.honse$stored.clear();
    }

    @Inject(method = "aiStep", at = @At("HEAD"))
    private void honse$weighDown(CallbackInfo info) {
        if (!this.level().isClientSide() && this.tickCount % 5 == 0 && Luggage.canCarry((AbstractHorse) (Object) this)) {
            Luggage.weighDown((AbstractHorse) (Object) this, this.inventory);
        }
    }
}
