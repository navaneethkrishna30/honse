package dev.honse.whistle;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.UUID;
import net.minecraft.core.UUIDUtil;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.ComponentSerialization;

/** The horse that a whistle calls. */
public record Bond(UUID horse, Component name) {
    public static final Codec<Bond> CODEC = RecordCodecBuilder.create(bond -> bond.group(
            UUIDUtil.CODEC.fieldOf("horse").forGetter(Bond::horse),
            ComponentSerialization.CODEC.fieldOf("name").forGetter(Bond::name)
    ).apply(bond, Bond::new));
}
