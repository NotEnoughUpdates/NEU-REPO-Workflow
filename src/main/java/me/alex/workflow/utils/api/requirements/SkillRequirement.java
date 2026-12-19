package me.alex.workflow.utils.api.requirements;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import org.apache.commons.text.WordUtils;

import java.util.List;

public record SkillRequirement(String skill, int level) implements Requirement {
	public static final MapCodec<SkillRequirement> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
		Codec.STRING.fieldOf("skill").forGetter(SkillRequirement::skill),
		Codec.INT.fieldOf("level").forGetter(SkillRequirement::level)
	).apply(instance, SkillRequirement::new));

	static List<String> IGNORED_ITEMS = List.of("WINTER_ROD", "FARMER_ROD", "SPONGE_ROD", "AUGER_ROD", "ICE_ROD", "YETI_ROD");

	@Override
	public String getType() {
		return "SKILL";
	}

	@Override
	public List<String> getIgnoredItems() {
		return IGNORED_ITEMS;
	}

	@Override
	public String getExpectedLine() {
		String skillName = WordUtils.capitalizeFully(this.skill());
		return "§4❣ §cRequires §a%s Skill %s§c.".formatted(skillName, this.level());
	}
}
