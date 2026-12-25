package dev.horsegear.client;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.rendering.v1.LivingEntityRenderLayerRegistrationCallback;
import net.fabricmc.fabric.api.client.rendering.v1.RenderStateDataKey;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.animal.equine.HorseModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.SimpleEquipmentLayer;
import net.minecraft.client.renderer.entity.state.EquineRenderState;
import net.minecraft.client.resources.model.EquipmentClientInfo;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.item.ItemStack;

public class HorseGearClient implements ClientModInitializer {
    public static final RenderStateDataKey<ItemStack> SHOES = RenderStateDataKey.create(() -> "horseshoes");

    /**
     * The shoes are a second horse armor whose texture only covers the hooves. Packs like Fresh Animations replace
     * the horse armor model along with the horse, so the shoes stay on the hooves there too. An own model would not.
     */
    @Override
    public void onInitializeClient() {
        LivingEntityRenderLayerRegistrationCallback.EVENT.register((type, renderer, helper, context) -> {
            if (type == EntityTypes.HORSE) {
                helper.register(layer(renderer, context, ModelLayers.HORSE_ARMOR));
            } else if (type == EntityTypes.ZOMBIE_HORSE) {
                helper.register(layer(renderer, context, ModelLayers.UNDEAD_HORSE_ARMOR));
            }
        });
    }

    @SuppressWarnings("unchecked")
    private static SimpleEquipmentLayer<EquineRenderState, EntityModel<EquineRenderState>, HorseModel> layer(Object renderer, EntityRendererProvider.Context context, ModelLayerLocation model) {
        return new SimpleEquipmentLayer<>(
                (RenderLayerParent<EquineRenderState, EntityModel<EquineRenderState>>) renderer, context.getEquipmentRenderer(), EquipmentClientInfo.LayerType.HORSE_BODY,
                state -> state.getDataOrDefault(SHOES, ItemStack.EMPTY), new HorseModel(context.bakeLayer(model)), null, 3);
    }
}
