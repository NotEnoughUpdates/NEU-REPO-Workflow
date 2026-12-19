package me.alex.workflow.utils.api.requirements;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import org.apache.commons.text.WordUtils;

import java.util.List;
import java.util.Map;

public record KuudraRequirement(String kuudraTier) implements Requirement {
	public static final MapCodec<KuudraRequirement> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
		Codec.STRING.fieldOf("kuudra_tier").forGetter(KuudraRequirement::kuudraTier)
	).apply(instance, KuudraRequirement::new));

	static List<String> IGNORED_ITEMS = List.of();
	static Map<String, String> TIER_NAME_OVERRIDE = Map.of("NONE", "BASIC");

	@Override
	public String getType() {
		return "KUUDRA_COMPLETION";
	}

	@Override
	public List<String> getIgnoredItems() {
		return IGNORED_ITEMS;
	}

	@Override
	public String getExpectedLine() {
		String tier = TIER_NAME_OVERRIDE.getOrDefault(this.kuudraTier(), this.kuudraTier());
		String tierName = WordUtils.capitalizeFully(tier);
		return "§4❣ §cRequires Kuudra %s Tier Completion.".formatted(tierName);
	}
}
