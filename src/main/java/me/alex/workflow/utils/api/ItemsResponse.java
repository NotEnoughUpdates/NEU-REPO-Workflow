package me.alex.workflow.utils.api;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

import java.util.List;

public record ItemsResponse(List<Item> items) {
	public static Codec<ItemsResponse> CODEC = RecordCodecBuilder.create(instance -> instance.group(
		Item.CODEC.listOf().fieldOf("items").forGetter(ItemsResponse::items)
	).apply(instance, ItemsResponse::new));
}
