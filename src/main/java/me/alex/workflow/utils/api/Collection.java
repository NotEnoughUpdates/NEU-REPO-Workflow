package me.alex.workflow.utils.api;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

import java.util.List;

public record Collection(String name, List<CollectionTier> tiers, int maxTiers) {
	public static Codec<Collection> CODEC = RecordCodecBuilder.create(instance -> instance.group(
		Codec.STRING.fieldOf("name").forGetter(Collection::name),
		CollectionTier.CODEC.listOf().fieldOf("tiers").forGetter(Collection::tiers),
		Codec.INT.fieldOf("maxTiers").forGetter(Collection::maxTiers)
	).apply(instance, Collection::new));
}
