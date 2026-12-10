package me.alex.workflow.utils.api;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

import java.util.Map;

public record CollectionsResponse(Map<String, CollectionSkill> collections) {
	public static Codec<CollectionsResponse> CODEC = RecordCodecBuilder.create(instance -> instance.group(
		Codec.unboundedMap(Codec.STRING, CollectionSkill.CODEC).fieldOf("collections").forGetter(CollectionsResponse::collections)
	).apply(instance, CollectionsResponse::new));
}
