package dev.horsegear.client.mixin;

import dev.horsegear.HorseGear;
import dev.horsegear.client.HorseGearClient;
import net.minecraft.client.renderer.entity.AbstractHorseRenderer;
import net.minecraft.client.renderer.entity.state.EquineRenderState;
import net.minecraft.world.entity.animal.equine.AbstractHorse;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(AbstractHorseRenderer.class)
abstract class AbstractHorseRendererMixin {
    @Inject(method = "extractRenderState(Lnet/minecraft/world/entity/animal/equine/AbstractHorse;Lnet/minecraft/client/renderer/entity/state/EquineRenderState;F)V", at = @At("TAIL"))
    private void horsegear$showShoes(AbstractHorse horse, EquineRenderState state, float partialTicks, CallbackInfo info) {
        state.setData(HorseGearClient.SHOES, horse.getItemBySlot(HorseGear.SHOES).copy());
    }
}
