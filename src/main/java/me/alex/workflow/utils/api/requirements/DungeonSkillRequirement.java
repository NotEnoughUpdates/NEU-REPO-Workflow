package me.alex.workflow.utils.api.requirements;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import me.alex.workflow.utils.api.Item;
import org.apache.commons.text.WordUtils;

import java.util.List;

public record DungeonSkillRequirement(String dungeonType, int level) implements Requirement {
	public static final MapCodec<DungeonSkillRequirement> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
		Codec.STRING.fieldOf("dungeon_type").forGetter(DungeonSkillRequirement::dungeonType),
		Codec.INT.fieldOf("level").forGetter(DungeonSkillRequirement::level)
	).apply(instance, DungeonSkillRequirement::new));

	static List<String> IGNORED_ITEMS = List.of(
		"CRYPT_WITHERLORD_HELMET", "CRYPT_WITHERLORD_CHESTPLATE", "CRYPT_WITHERLORD_LEGGINGS",
		"CRYPT_WITHERLORD_BOOTS", "STINGER_BOW"
	);

	@Override
	public String getType() {
		return "DUNGEON_SKILL";
	}

	@Override
	public boolean isIgnoredItem(Item item) {
		if (item.dungeonConversionCosts().isPresent()) return true;
		return Requirement.super.isIgnoredItem(item);
	}

	@Override
	public List<String> getIgnoredItems() {
		return IGNORED_ITEMS;
	}

	@Override
	public String getExpectedLine() {
		String dungeonName = WordUtils.capitalizeFully(this.dungeonType());
		return "§4❣ §cRequires %s Skill %s.".formatted(dungeonName, this.level());
	}
}
