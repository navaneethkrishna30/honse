package dev.honse.mixin;

import dev.honse.Honse;
import net.minecraft.world.Container;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.animal.equine.AbstractHorse;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractMountInventoryMenu;
import net.minecraft.world.inventory.ArmorSlot;
import net.minecraft.world.inventory.HorseInventoryMenu;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(HorseInventoryMenu.class)
abstract class HorseInventoryMenuMixin extends AbstractMountInventoryMenu {
    @Unique
    private Slot honse$shoes;

    private HorseInventoryMenuMixin(int id, Inventory inventory, Container container, LivingEntity mount) {
        super(id, inventory, container, mount);
    }

    /** The slot comes last, because vanilla counts on the order of the others. */
    @Inject(method = "<init>", at = @At("TAIL"))
    private void honse$addShoeSlot(int id, Inventory inventory, Container container, AbstractHorse horse, int columns, CallbackInfo info) {
        this.honse$shoes = this.addSlot(new ArmorSlot(horse.createEquipmentSlotContainer(Honse.SHOES), horse, Honse.SHOES, 0, 8, 54, Honse.id("container/slot/horseshoe")) {
            @Override
            public boolean isActive() {
                return Honse.canWearShoes(horse);
            }
        });
    }

    /** Shift-clicking to and from the horseshoe slot. */
    @Override
    public ItemStack quickMoveStack(Player player, int index) {
        Slot from = this.slots.get(index);
        Slot shoes = this.honse$shoes;
        int playerStart = 2 + this.mountContainer.getContainerSize();
        boolean takeOff = from == shoes;
        boolean putOn = !takeOff && index >= playerStart && shoes.mayPlace(from.getItem()) && !shoes.hasItem();
        if (!from.hasItem() || !takeOff && !putOn) {
            return super.quickMoveStack(player, index);
        }

        ItemStack stack = from.getItem();
        ItemStack before = stack.copy();
        boolean moved = takeOff ? this.moveItemStackTo(stack, playerStart, shoes.index, true) : this.moveItemStackTo(stack, shoes.index, shoes.index + 1, false);
        if (!moved) {
            return ItemStack.EMPTY;
        }
        if (stack.isEmpty()) {
            from.setByPlayer(ItemStack.EMPTY);
        } else {
            from.setChanged();
        }
        return before;
    }
}
