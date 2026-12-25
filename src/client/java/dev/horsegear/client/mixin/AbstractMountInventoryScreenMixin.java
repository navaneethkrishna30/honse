package dev.horsegear.client.mixin;

import com.llamalad7.mixinextras.sugar.Local;
import dev.horsegear.HorseGear;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.gui.screens.inventory.AbstractMountInventoryScreen;
import net.minecraft.client.gui.screens.inventory.HorseInventoryScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.AbstractMountInventoryMenu;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(AbstractMountInventoryScreen.class)
abstract class AbstractMountInventoryScreenMixin<T extends AbstractMountInventoryMenu> extends AbstractContainerScreen<T> {
    @Shadow
    @Final
    protected LivingEntity mount;

    private AbstractMountInventoryScreenMixin(T menu, Inventory inventory, Component title) {
        super(menu, inventory, title);
    }

    @Shadow
    protected abstract void extractSlot(GuiGraphicsExtractor graphics, int x, int y);

    /** The frame of the horseshoe slot, below the armor slot. 26.4 dropped the mouse arguments, so this only takes the graphics. */
    @Inject(method = "extractBackground", at = @At("TAIL"))
    private void horsegear$shoeSlot(CallbackInfo info, @Local(argsOnly = true) GuiGraphicsExtractor graphics) {
        if ((Object) this instanceof HorseInventoryScreen && HorseGear.canWearShoes(this.mount)) {
            this.extractSlot(graphics, this.leftPos + 7, this.topPos + 53);
        }
    }
}
