<img src="src/main/resources/assets/horse-gear/icon.png" width="128" align="right" alt="Logo: a diamond horseshoe on green">

# Horse Gear

Horseshoes for your horse, and horse armor that works like your own armor.

A Fabric mod for Minecraft 26.3 and newer. The server and every player need it, together with [Fabric API](https://modrinth.com/mod/fabric-api).

## Horseshoes

Copper, iron, gold and diamond, crafted like boots with one more on top:

```
. X .
X . X
X . X
```

A netherite horseshoe is a diamond one upgraded at a smithing table. One horseshoe item covers all four hooves.

- They give the same armor and have the same durability as boots.
- Right-click a tamed horse to put them on, or use the new slot in its inventory. Dispensers work too. Shears take them off.
- They take every enchantment that boots take. With Frost Walker the horse freezes water as it walks. With Feather Falling it survives longer falls.

## Horse armor

- It has the durability of a chestplate and wears down when the horse is hurt.
- It takes every enchantment that a chestplate takes, at the enchanting table and at the anvil.
- An anvil repairs it with its own material.

## Good to know

- Horses don't pick up experience, so Mending on their gear uses what you pick up while riding.
- Horses and zombie horses can wear both. Donkeys, mules and skeleton horses can't, like with vanilla horse armor.
- Sunlight does not wear down the armor of zombie horses.
- Frost Walker only freezes water while the horse stands or walks. After a big jump it can land in the water, like you would.

## Build

Needs Java 25. `./gradlew build` puts the mod in `build/libs`. `java tools/MakeTextures.java` draws all textures again; add `tilted`, `pair` or `heavy` for another item icon.

## License

[MIT](LICENSE.txt). You can freely use, copy, change and share this mod, also in your own mods, modpacks and videos. In return, credit it with a link to this repository: <https://github.com/navaneethkrishna30/horse-gear>. The license text has that link, so keep the text with every copy.
