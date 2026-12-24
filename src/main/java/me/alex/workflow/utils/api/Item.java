package me.alex.workflow.utils.api;

import com.mojang.serialization.Codec;
import com.mojang.serialization.Dynamic;
import com.mojang.serialization.codecs.RecordCodecBuilder;

import java.util.List;
import java.util.Optional;

public record Item(String id, String material, Optional<String> itemModel, String name, Optional<String> category,
				   Optional<List<Dynamic<?>>> requirements, Optional<Dynamic<?>> dungeonConversionCosts,
				   Optional<Dynamic<?>> skin) {
	public static Codec<Item> CODEC = RecordCodecBuilder.create(instance -> instance.group(
		Codec.STRING.fieldOf("id").forGetter(Item::id),
		Codec.STRING.fieldOf("material").forGetter(Item::material),
		Codec.STRING.optionalFieldOf("item_model").forGetter(Item::itemModel),
		Codec.STRING.fieldOf("name").forGetter(Item::name),
		Codec.STRING.optionalFieldOf("category").forGetter(Item::category),
		Codec.PASSTHROUGH.listOf().optionalFieldOf("requirements").forGetter(Item::requirements),
		Codec.PASSTHROUGH.optionalFieldOf("dungeon_item_conversion_cost").forGetter(Item::dungeonConversionCosts),
		Codec.PASSTHROUGH.optionalFieldOf("skin").forGetter(Item::skin)
	).apply(instance, Item::new));
}
