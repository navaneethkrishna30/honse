package dev.honse;

import java.util.List;
import net.fabricmc.fabric.api.item.v1.EnchantmentEvents;
import net.fabricmc.fabric.api.util.TriState;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.Enchantment;

/** Lets only the enchantments from the config onto horseshoes and horse armor. */
final class ConfigEnchantments {
    private static final TagKey<Item> HORSESHOES = TagKey.create(Registries.ITEM, Honse.id("horseshoes"));
    private static final TagKey<Item> HORSE_ARMOR = TagKey.create(Registries.ITEM, Honse.id("horse_armor"));

    static void init() {
        EnchantmentEvents.ALLOW_ENCHANTING.register((enchantment, item, context) -> {
            if (item.is(HORSESHOES)) {
                return decide(Config.get().shoeEnchantments, enchantment, item);
            }
            return item.is(HORSE_ARMOR) ? decide(Config.get().armorEnchantments, enchantment, item) : TriState.DEFAULT;
        });
    }

    private static TriState decide(List<String> allowed, Holder<Enchantment> enchantment, ItemStack item) {
        // Vanilla knows best where the ones that belong here can be found, such as Mending never at the table
        boolean usual = enchantment.value().isSupportedItem(item);
        if (allowed.stream().anyMatch(name -> matches(name, enchantment, usual))) {
            return usual ? TriState.DEFAULT : TriState.TRUE;
        }
        return TriState.FALSE;
    }

    private static boolean matches(String name, Holder<Enchantment> enchantment, boolean usual) {
        if (name.equals("*")) {
            return usual;
        }
        Identifier id = Identifier.tryParse(name.startsWith("#") ? name.substring(1) : name);
        return id != null && (name.startsWith("#") ? enchantment.is(TagKey.create(Registries.ENCHANTMENT, id)) : enchantment.is(id));
    }

    private ConfigEnchantments() {}
}
