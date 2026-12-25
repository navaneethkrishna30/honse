<img src="src/main/resources/assets/honse/icon.png" width="128" align="right" alt="A white horse sticking its tongue out">

# Honse

Horseshoes, horse armor that works like your own armor, a whistle that calls your horse, and room for its luggage.

A Fabric mod for Minecraft 26.3 and newer. The server and every player need it, together with [Fabric API](https://modrinth.com/mod/fabric-api).

## Horseshoes

Leather, copper, iron, gold and diamond, crafted like boots with one more on top:

```
. X .
X . X
X . X
```

A netherite horseshoe is a diamond one upgraded at a smithing table. One horseshoe item covers all four hooves.

- They give the same armor and have the same durability as boots.
- Right-click a tamed horse to put them on, or use the new slot in its inventory. Dispensers work too. Shears take them off.
- They take every enchantment that boots take. With Frost Walker the horse freezes water as it walks. With Feather Falling it survives longer falls.
- The leather one works like leather boots: the horse walks on powder snow without sinking in, and doesn't freeze. It can be dyed, and washed in a cauldron.

## Horse armor

- It has the durability of a chestplate and wears down when the horse is hurt.
- It takes every enchantment that a chestplate takes, at the enchanting table and at the anvil.
- An anvil repairs it with its own material.

## Horse whistle

Craft any goat horn, an amethyst shard, an ender pearl and a diamond together, in any order.

- Right-click your tamed horse to link the whistle to it. To link another horse, crouch and right-click it with an empty offhand.
- Blow it, and the horse rises from the ground nearby and gallops to you, from anywhere in the same dimension.
- It never wears out. There is a short pause of 3 seconds between calls.
- Only the horse's owner can link it. The whistle itself can be given away.

## Luggage

Horses have 15 slots, in their inventory next to the saddle. No chest needed. Every used slot makes the horse 5% slower and its jumps 5% lower, so a full horse has only a quarter of its speed and jump height left.

## Good to know

- Horses don't pick up experience, so Mending on their gear uses what you pick up while riding.
- All of this is for horses and zombie horses. Donkeys, mules and skeleton horses stay as they are.
- Sunlight does not wear down the armor of zombie horses.
- Frost Walker only freezes water while the horse stands or walks. After a big jump it can land in the water, like you would.

## Build

Needs Java 25. `./gradlew build` puts the mod in `build/libs`. `java tools/MakeTextures.java` draws all textures again; add `tilted`, `pair` or `heavy` for another item icon.

## License

[MIT](LICENSE.txt). You can freely use, copy, change and share this mod, also in your own mods, modpacks and videos. In return, credit it with a link to this repository: <https://github.com/navaneethkrishna30/honse>. The license text has that link, so keep the text with every copy.
