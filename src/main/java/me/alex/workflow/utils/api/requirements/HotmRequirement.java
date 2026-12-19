package me.alex.workflow.utils.api.requirements;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

import java.util.List;

public record HotmRequirement(int tier) implements Requirement {
	public static final MapCodec<HotmRequirement> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
		Codec.INT.fieldOf("tier").forGetter(HotmRequirement::tier)
	).apply(instance, HotmRequirement::new));

	static List<String> IGNORED_ITEMS = List.of(
		"SAPPHIRE_POLISHED_DRILL_ENGINE", "RUBY_POLISHED_DRILL_ENGINE", "AMBER_POLISHED_DRILL_ENGINE",
		"PERFECTLY_CUT_FUEL_TANK"
	);

	@Override
	public String getType() {
		return "HEART_OF_THE_MOUNTAIN";
	}

	@Override
	public List<String> getIgnoredItems() {
		return IGNORED_ITEMS;
	}

	@Override
	public String getExpectedLine() {
		return "§4❣ §cRequires §5Heart of the Mountain Tier %s§c.".formatted(this.tier());
	}
}
