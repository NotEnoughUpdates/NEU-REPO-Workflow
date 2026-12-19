package me.alex.workflow.utils.api.requirements;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import de.hysky.skyblocker.utils.RomanNumerals;
import org.apache.commons.text.WordUtils;

import java.util.List;
import java.util.Map;

public record CollectionRequirement(String collection, int tier) implements Requirement {
	public static final MapCodec<CollectionRequirement> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
		Codec.STRING.fieldOf("collection").forGetter(CollectionRequirement::collection),
		Codec.INT.fieldOf("tier").forGetter(CollectionRequirement::tier)
	).apply(instance, CollectionRequirement::new));

	static List<String> IGNORED_ITEMS = List.of();
	static Map<String, String> NAME_OVERRIDE = Map.of(
		"WATER_LILY", "LILY_PAD",
		"SLIME_BALL", "SLIMEBALL",
		"RAW_FISH", "RAW_COD"
	);

	@Override
	public String getType() {
		return "COLLECTION";
	}

	@Override
	public List<String> getIgnoredItems() {
		return IGNORED_ITEMS;
	}

	@Override
	public String getExpectedLine() {
		String collection = NAME_OVERRIDE.getOrDefault(this.collection(), this.collection());
		String collectionName = WordUtils.capitalizeFully(collection.replace("_", " "));
		String numeral = RomanNumerals.decimalToRoman(this.tier());
		return "§4❣ §cRequires §a%s Collection %s§c.".formatted(collectionName, numeral);
	}
}
