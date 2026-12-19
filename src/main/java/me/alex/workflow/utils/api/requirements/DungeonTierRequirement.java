package me.alex.workflow.utils.api.requirements;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import de.hysky.skyblocker.utils.RomanNumerals;

import java.util.List;
import java.util.Map;

public record DungeonTierRequirement(String dungeonType, int tier) implements Requirement {
	public static final MapCodec<DungeonTierRequirement> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
		Codec.STRING.fieldOf("dungeon_type").forGetter(DungeonTierRequirement::dungeonType),
		Codec.INT.fieldOf("tier").forGetter(DungeonTierRequirement::tier)
	).apply(instance, DungeonTierRequirement::new));

	static List<String> IGNORED_ITEMS = List.of();
	static Map<String, String> NAME_MAP = Map.of(
		"CATACOMBS", "The Catacombs",
		"MASTER_CATACOMBS", "Master Mode The Catacombs"
	);

	@Override
	public String getType() {
		return "DUNGEON_TIER";
	}

	@Override
	public List<String> getIgnoredItems() {
		return IGNORED_ITEMS;
	}

	/// Master mode lines can wrap onto the next line.
	@Override
	public boolean containsExpectedLines(List<String> lore) {
		String expectedLine = getExpectedLine();
		for (String line : lore.reversed()) {
			if (expectedLine.startsWith(line)) return true;
		}
		return false;
	}

	@Override
	public String getExpectedLine() {
		String dungeonName = NAME_MAP.getOrDefault(this.dungeonType, this.dungeonType);
		String numeral = RomanNumerals.decimalToRoman(this.tier);
		return "§4❣ §cRequires %s Floor %s Completion.".formatted(dungeonName, numeral);
	}
}
