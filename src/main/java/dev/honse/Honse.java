package dev.honse;

import dev.honse.whistle.Bond;
import dev.honse.whistle.Calls;
import dev.honse.whistle.WhistleItem;
import java.util.LinkedHashMap;
import java.util.Map;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.creativetab.v1.CreativeModeTabEvents;
import net.fabricmc.fabric.api.item.v1.DefaultItemComponentEvents;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.Registry;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.tags.EntityTypeTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.enchantment.Enchantable;
import net.minecraft.world.item.enchantment.Repairable;
import net.minecraft.world.item.equipment.ArmorMaterial;
import net.minecraft.world.item.equipment.ArmorMaterials;
import net.minecraft.world.item.equipment.ArmorType;
import net.minecraft.world.item.equipment.EquipmentAsset;
import net.minecraft.world.item.equipment.EquipmentAssets;
import net.minecraft.world.item.equipment.Equippable;

public class Honse implements ModInitializer {
    public static final String ID = "honse";

    /** Horseshoes go in the feet slot, which every mob already has. So boots enchantments work on them as they are. */
    public static final EquipmentSlot SHOES = EquipmentSlot.FEET;

    /** Vanilla horse armor gets what a chestplate has: durability, repairing and enchanting. */
    private static final Map<Item, ArmorMaterial> HORSE_ARMOR = Map.of(
            Items.LEATHER_HORSE_ARMOR, ArmorMaterials.LEATHER,
            Items.COPPER_HORSE_ARMOR, ArmorMaterials.COPPER,
            Items.IRON_HORSE_ARMOR, ArmorMaterials.IRON,
            Items.GOLDEN_HORSE_ARMOR, ArmorMaterials.GOLD,
            Items.DIAMOND_HORSE_ARMOR, ArmorMaterials.DIAMOND,
            Items.NETHERITE_HORSE_ARMOR, ArmorMaterials.NETHERITE);

    /** Its wearer walks on powder snow, like with leather boots. */
    public static Item leatherHorseshoe;

    /** Which horse a whistle calls. */
    public static DataComponentType<Bond> bond;

    public static Identifier id(String path) {
        return Identifier.fromNamespaceAndPath(ID, path);
    }

    /** What a hit wears down this time. */
    public static EquipmentSlot[] wornByHit(RandomSource random) {
        return random.nextDouble() < Config.get().wear ? new EquipmentSlot[]{EquipmentSlot.BODY, Honse.SHOES} : new EquipmentSlot[0];
    }

    /** Horses and zombie horses: the same ones that can wear horse armor. */
    public static boolean canWearShoes(Entity entity) {
        return entity.is(EntityTypeTags.CAN_WEAR_HORSE_ARMOR);
    }

    @Override
    public void onInitialize() {
        Config.load();
        ConfigEnchantments.init();

        Map<Item, ArmorMaterial> shoes = new LinkedHashMap<>();
        leatherHorseshoe = registerShoe("leather", ArmorMaterials.LEATHER, new Item.Properties());
        shoes.put(leatherHorseshoe, ArmorMaterials.LEATHER);
        shoes.put(registerShoe("copper", ArmorMaterials.COPPER, new Item.Properties()), ArmorMaterials.COPPER);
        shoes.put(registerShoe("iron", ArmorMaterials.IRON, new Item.Properties()), ArmorMaterials.IRON);
        shoes.put(registerShoe("golden", ArmorMaterials.GOLD, new Item.Properties()), ArmorMaterials.GOLD);
        shoes.put(registerShoe("diamond", ArmorMaterials.DIAMOND, new Item.Properties()), ArmorMaterials.DIAMOND);
        shoes.put(registerShoe("netherite", ArmorMaterials.NETHERITE, new Item.Properties().fireResistant()), ArmorMaterials.NETHERITE);

        bond = Registry.register(BuiltInRegistries.DATA_COMPONENT_TYPE, id("bond"), DataComponentType.<Bond>builder()
                .persistent(Bond.CODEC).networkSynchronized(ByteBufCodecs.fromCodecWithRegistries(Bond.CODEC)).build());
        ResourceKey<Item> whistleKey = ResourceKey.create(Registries.ITEM, id("horse_whistle"));
        Item whistle = Registry.register(BuiltInRegistries.ITEM, whistleKey, new WhistleItem(new Item.Properties().stacksTo(1).setId(whistleKey)));
        CreativeModeTabEvents.modifyOutputEvent(CreativeModeTabs.TOOLS_AND_UTILITIES).register(tab -> tab.insertAfter(Items.SADDLE, whistle));
        Calls.init();

        // The mod was called Horse Gear up to 1.0.1. This keeps the items from those worlds.
        for (Item shoe : shoes.keySet()) {
            Identifier name = BuiltInRegistries.ITEM.getKey(shoe);
            BuiltInRegistries.ITEM.addAlias(Identifier.fromNamespaceAndPath("horse-gear", name.getPath()), name);
        }

        CreativeModeTabEvents.modifyOutputEvent(CreativeModeTabs.COMBAT)
                .register(tab -> tab.insertAfter(Items.NETHERITE_HORSE_ARMOR, shoes.keySet().toArray(Item[]::new)));
        DefaultItemComponentEvents.MODIFY.register(context -> {
            shoes.forEach((shoe, material) -> context.modify(shoe, (components, registries, item) -> {
                ResourceKey<EquipmentAsset> look = ResourceKey.create(EquipmentAssets.ROOT_ID, BuiltInRegistries.ITEM.getKey(shoe));
                components.set(DataComponents.EQUIPPABLE, equippable(SHOES, material.equipSound(), look, registries));
            }));
            HORSE_ARMOR.forEach((armor, material) -> context.modify(armor, (components, registries, item) -> {
                components.set(DataComponents.MAX_DAMAGE, ArmorType.CHESTPLATE.getDurability(material.durability()));
                components.set(DataComponents.DAMAGE, 0);
                components.set(DataComponents.ENCHANTABLE, new Enchantable(material.enchantmentValue()));
                components.set(DataComponents.REPAIRABLE, new Repairable(registries.lookupOrThrow(Registries.ITEM).getOrThrow(material.repairIngredient())));
                components.set(DataComponents.EQUIPPABLE, equippable(EquipmentSlot.BODY, sound("entity.horse.armor", registries), material.assetId(), registries));
            }));
        });
    }

    /** Who can wear it is added in onInitialize, where 26.3 and 26.4 offer the same way to look up a tag. */
    private static Item registerShoe(String name, ArmorMaterial material, Item.Properties properties) {
        ResourceKey<Item> key = ResourceKey.create(Registries.ITEM, id(name + "_horseshoe"));
        return Registry.register(BuiltInRegistries.ITEM, key, new Item(properties.humanoidArmor(material, ArmorType.BOOTS).setId(key)));
    }

    /** Like vanilla horse armor, except that it wears down when the horse is hurt. */
    private static Equippable equippable(EquipmentSlot slot, Holder<SoundEvent> sound, ResourceKey<EquipmentAsset> look, HolderLookup.Provider registries) {
        return Equippable.builder(slot)
                .setEquipSound(sound)
                .setAsset(look)
                .setAllowedEntities(registries.lookupOrThrow(Registries.ENTITY_TYPE).getOrThrow(EntityTypeTags.CAN_WEAR_HORSE_ARMOR))
                .setCanBeSheared(true)
                .setShearingSound(sound("item.horse_armor.unequip", registries))
                .build();
    }

    /** By name, because the fields in SoundEvents have another type in 26.4 and one jar has to fit both. */
    private static Holder<SoundEvent> sound(String name, HolderLookup.Provider registries) {
        return registries.lookupOrThrow(Registries.SOUND_EVENT).getOrThrow(ResourceKey.create(Registries.SOUND_EVENT, Identifier.withDefaultNamespace(name)));
    }
}
