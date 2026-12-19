package me.alex.workflow.utils.api.requirements;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import org.apache.commons.text.WordUtils;

import java.util.List;

public record SlayerRequirement(String bossType, int level) implements Requirement {
	public static final MapCodec<SlayerRequirement> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
		Codec.STRING.fieldOf("slayer_boss_type").forGetter(SlayerRequirement::bossType),
		Codec.INT.fieldOf("level").forGetter(SlayerRequirement::level)
	).apply(instance, SlayerRequirement::new));

	static List<String> IGNORED_ITEMS = List.of();

	@Override
	public String getType() {
		return "SLAYER";
	}

	@Override
	public List<String> getIgnoredItems() {
		return IGNORED_ITEMS;
	}

	@Override
	public String getExpectedLine() {
		String slayerName = WordUtils.capitalizeFully(this.bossType);
		return "§4☠ §cRequires §5%s Slayer %s§c.".formatted(slayerName, this.level());
	}
}
