package dev.horsegear.client;

import dev.horsegear.HorseGear;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.rendering.v1.LivingEntityRenderLayerRegistrationCallback;
import net.fabricmc.fabric.api.client.rendering.v1.ModelLayerRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.RenderStateDataKey;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.animal.equine.AbstractEquineModel;
import net.minecraft.client.model.animal.equine.HorseModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.MeshTransformer;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.SimpleEquipmentLayer;
import net.minecraft.client.renderer.entity.state.EquineRenderState;
import net.minecraft.client.resources.model.EquipmentClientInfo;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.item.ItemStack;

public class HorseGearClient implements ClientModInitializer {
    public static final RenderStateDataKey<ItemStack> SHOES = RenderStateDataKey.create(() -> "horseshoes");
    private static final ModelLayerLocation HORSE = new ModelLayerLocation(HorseGear.id("horse"), "horseshoes");
    private static final ModelLayerLocation ZOMBIE_HORSE = new ModelLayerLocation(HorseGear.id("zombie_horse"), "horseshoes");

    @Override
    public void onInitializeClient() {
        // Vanilla draws living horses 10% bigger than undead ones.
        ModelLayerRegistry.registerModelLayer(HORSE, () -> shoes().apply(MeshTransformer.scaling(1.1F)));
        ModelLayerRegistry.registerModelLayer(ZOMBIE_HORSE, HorseGearClient::shoes);
        LivingEntityRenderLayerRegistrationCallback.EVENT.register((type, renderer, helper, context) -> {
            if (type == EntityTypes.HORSE) {
                helper.register(layer(renderer, context, HORSE));
            } else if (type == EntityTypes.ZOMBIE_HORSE) {
                helper.register(layer(renderer, context, ZOMBIE_HORSE));
            }
        });
    }

    @SuppressWarnings("unchecked")
    private static SimpleEquipmentLayer<EquineRenderState, EntityModel<EquineRenderState>, HorseModel> layer(Object renderer, EntityRendererProvider.Context context, ModelLayerLocation model) {
        return new SimpleEquipmentLayer<>(
                (RenderLayerParent<EquineRenderState, EntityModel<EquineRenderState>>) renderer, context.getEquipmentRenderer(), EquipmentClientInfo.LayerType.HORSE_BODY,
                state -> state.getDataOrDefault(SHOES, ItemStack.EMPTY), new HorseModel(context.bakeLayer(model)), null, 2);
    }

    /** The horse's own skeleton, so the shoes follow its legs, but with only a rim and a toe clip on each hoof. */
    private static LayerDefinition shoes() {
        MeshDefinition mesh = AbstractEquineModel.createBodyMesh(CubeDeformation.NONE);
        PartDefinition root = mesh.getRoot().clearRecursively();
        shoe(root, "left_hind_leg", -3, -1, 4, 7);
        shoe(root, "right_hind_leg", -1, -1, -4, 7);
        shoe(root, "left_front_leg", -3, -1.9F, 4, -10);
        shoe(root, "right_front_leg", -1, -1.9F, -4, -10);
        return LayerDefinition.create(mesh, 32, 16);
    }

    private static void shoe(PartDefinition root, String leg, float x, float z, float legX, float legZ) {
        root.addOrReplaceChild(leg, CubeListBuilder.create()
                .texOffs(0, 0).addBox(x, 8.99F, z, 4, 1, 4, new CubeDeformation(0.35F, 0.01F, 0.35F))
                .texOffs(0, 6).addBox(x + 1, 7.99F, z, 2, 1, 1, new CubeDeformation(0, 0, 0.25F)),
                PartPose.offset(legX, 14, legZ));
    }
}
