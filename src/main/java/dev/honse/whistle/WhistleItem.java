package dev.honse.whistle;

import dev.honse.Config;
import dev.honse.Honse;
import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.animal.equine.AbstractHorse;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemUseAnimation;
import net.minecraft.world.item.component.ItemLore;
import net.minecraft.world.level.Level;
import org.jspecify.annotations.Nullable;

public class WhistleItem extends Item {
    public WhistleItem(Properties properties) {
        super(properties);
    }

    /** Null while it has no horse. */
    public static @Nullable Bond bond(ItemStack whistle) {
        return whistle.get(Honse.bond);
    }

    /** The first link is a plain right-click on a tamed horse. After that, a plain right-click mounts as usual. */
    @Override
    public InteractionResult interactLivingEntity(ItemStack whistle, Player player, LivingEntity target, InteractionHand hand) {
        return target instanceof AbstractHorse horse && bond(whistle) == null ? link(whistle, player, horse) : InteractionResult.PASS;
    }

    /** Crouching with an empty offhand links another horse. This comes before the horse's inventory opens. */
    public static InteractionResult relink(Player player, AbstractHorse horse, InteractionHand hand) {
        ItemStack held = player.getItemInHand(hand);
        boolean asked = hand == InteractionHand.MAIN_HAND && held.getItem() instanceof WhistleItem && player.isSecondaryUseActive() && player.getOffhandItem().isEmpty();
        return asked ? link(held, player, horse) : InteractionResult.PASS;
    }

    private static InteractionResult link(ItemStack whistle, Player player, AbstractHorse horse) {
        if (!Honse.canWearShoes(horse) || !horse.isTamed()) {
            return InteractionResult.PASS;
        }
        if (player instanceof ServerPlayer owner) {
            // Whoever holds the whistle can call the horse away, so only its owner can make one. It can be given away.
            if (Config.get().ownerOnly && horse.getOwnerReference() != null && !horse.getOwnerReference().getUUID().equals(owner.getUUID())) {
                owner.sendOverlayMessage(Component.translatable("message.honse.not_yours"));
                return InteractionResult.SUCCESS;
            }
            Component name = horse.getDisplayName().copy().withStyle(ChatFormatting.WHITE);
            whistle.set(Honse.bond, new Bond(horse.getUUID(), name));
            whistle.set(DataComponents.LORE, new ItemLore(List.of(Component.translatable("item.honse.horse_whistle.calls", name)
                    .withStyle(style -> style.withItalic(false).withColor(ChatFormatting.GRAY)))));
            Herd.remember(horse);
            Tune.play(owner.level(), owner, Tune.LINK);
            Effects.link(owner.level(), horse);
            owner.sendOverlayMessage(Component.translatable("message.honse.linked", horse.getDisplayName()));
        }
        return InteractionResult.SUCCESS;
    }

    @Override
    public InteractionResult use(Level level, Player player, InteractionHand hand) {
        ItemStack whistle = player.getItemInHand(hand);
        Bond bond = bond(whistle);
        if (bond == null) {
            if (player instanceof ServerPlayer caller) {
                caller.sendOverlayMessage(Component.translatable("message.honse.no_horse"));
            }
            return InteractionResult.FAIL;
        }
        if (player instanceof ServerPlayer caller) {
            Tune.play(caller.level(), caller, Tune.CALL);
            Calls.call(caller, bond);
            if (Config.get().whistleCooldown > 0) {
                caller.getCooldowns().addCooldown(whistle, Config.get().whistleCooldown); // tells the client too
            }
        }
        player.startUsingItem(hand);
        return InteractionResult.CONSUME;
    }

    @Override
    public int getUseDuration(ItemStack whistle, LivingEntity user) {
        return 20;
    }

    @Override
    public ItemUseAnimation getUseAnimation(ItemStack whistle) {
        return ItemUseAnimation.TOOT_HORN;
    }
}
