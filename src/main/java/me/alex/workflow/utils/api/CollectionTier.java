package me.alex.workflow.utils.api;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

import java.util.List;

public record CollectionTier(int tier, int amountRequired, List<String> unlocks) {
	public static Codec<CollectionTier> CODEC = RecordCodecBuilder.create(instance -> instance.group(
		Codec.INT.fieldOf("tier").forGetter(CollectionTier::tier),
		Codec.INT.fieldOf("amountRequired").forGetter(CollectionTier::amountRequired),
		Codec.STRING.listOf().fieldOf("unlocks").forGetter(CollectionTier::unlocks)
	).apply(instance, CollectionTier::new));
}
