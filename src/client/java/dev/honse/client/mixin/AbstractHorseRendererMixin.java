package dev.honse.client.mixin;

import dev.honse.Honse;
import dev.honse.client.HonseClient;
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
    private void honse$showShoes(AbstractHorse horse, EquineRenderState state, float partialTicks, CallbackInfo info) {
        state.setData(HonseClient.SHOES, horse.getItemBySlot(Honse.SHOES).copy());
    }
}
