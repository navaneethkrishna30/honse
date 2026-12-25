package dev.honse;

import net.minecraft.core.Holder;
import net.minecraft.resources.Identifier;
import net.minecraft.world.Container;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.animal.equine.AbstractHorse;
import net.minecraft.world.entity.animal.equine.Horse;
import net.minecraft.world.entity.animal.equine.ZombieHorse;

/** Horses carry items like donkeys do, but every used slot makes them slower and their jumps lower. */
public final class Luggage {
    /** Times three rows: 15 slots. */
    public static final int COLUMNS = 5;
    public static final String SAVED_AS = "honse:luggage";
    private static final double COST_PER_SLOT = 0.05;
    private static final Identifier MODIFIER = Honse.id("luggage");

    public static boolean canCarry(AbstractHorse horse) {
        return horse instanceof Horse || horse instanceof ZombieHorse;
    }

    public static void weighDown(AbstractHorse horse, Container items) {
        int used = 0;
        for (int slot = 0; slot < items.getContainerSize(); slot++) {
            if (!items.getItem(slot).isEmpty()) {
                used++;
            }
        }
        double left = 1 - used * COST_PER_SLOT;
        change(horse, Attributes.MOVEMENT_SPEED, left);
        AttributeInstance jump = horse.getAttribute(Attributes.JUMP_STRENGTH);
        if (jump != null) {
            change(horse, Attributes.JUMP_STRENGTH, used == 0 ? 1 : jumpFactor(jump.getBaseValue(), left));
        }
    }

    private static void change(AbstractHorse horse, Holder<Attribute> attribute, double factor) {
        AttributeInstance value = horse.getAttribute(attribute);
        if (value == null) {
            return;
        }
        AttributeModifier old = value.getModifier(MODIFIER);
        if (factor == 1) {
            if (old != null) {
                value.removeModifier(MODIFIER);
            }
        } else if (old == null || old.amount() != factor - 1) {
            value.addOrUpdateTransientModifier(new AttributeModifier(MODIFIER, factor - 1, AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL));
        }
    }

    /** Half the strength is not half the height, so this looks for the strength that gives this part of the height. */
    static double jumpFactor(double strength, double heightLeft) {
        double wanted = jumpHeight(strength) * heightLeft;
        double low = 0, high = 1;
        for (int i = 0; i < 20; i++) {
            double middle = (low + high) / 2;
            if (jumpHeight(strength * middle) < wanted) {
                low = middle;
            } else {
                high = middle;
            }
        }
        return high;
    }

    /** Gravity and air drag as the game applies them each tick. */
    static double jumpHeight(double speed) {
        double height = 0;
        while (speed > 0) {
            height += speed;
            speed = (speed - 0.08) * 0.98;
        }
        return height;
    }

    private Luggage() {}
}
