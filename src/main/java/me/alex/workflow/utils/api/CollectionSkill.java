package me.alex.workflow.utils.api;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

import java.util.Map;

public record CollectionSkill(String name, Map<String, Collection> collectionItems) {
	public static Codec<CollectionSkill> CODEC = RecordCodecBuilder.create(instance -> instance.group(
		Codec.STRING.fieldOf("name").forGetter(CollectionSkill::name),
		Codec.unboundedMap(Codec.STRING, Collection.CODEC).fieldOf("items").forGetter(CollectionSkill::collectionItems)
	).apply(instance, CollectionSkill::new));
}
