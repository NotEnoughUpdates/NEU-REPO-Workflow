package me.alex.workflow.utils.api.requirements;

import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import me.alex.workflow.utils.api.Item;

import java.util.List;

public interface Requirement {
	String getType();

	String getExpectedLine();

	List<String> getIgnoredItems();

	default boolean isIgnoredItem(Item item) {
		return getIgnoredItems().contains(item.id());
	}

	default boolean containsExpectedLines(List<String> lore) {
		String expectedLine = getExpectedLine();
		for (String line : lore.reversed()) {
			if (line.equals(expectedLine)) return true;
		}
		return false;
	}

	Codec<? extends Requirement> DISPATCH = Codec.STRING.partialDispatch("type",
		action -> DataResult.success(action.getType()),
		type -> switch (type) {
			case "COLLECTION" -> DataResult.success(CollectionRequirement.CODEC);
			case "DUNGEON_SKILL" -> DataResult.success(DungeonSkillRequirement.CODEC);
			case "DUNGEON_TIER" -> DataResult.success(DungeonTierRequirement.CODEC);
			case "HEART_OF_THE_MOUNTAIN" -> DataResult.success(HotmRequirement.CODEC);
			case "KUUDRA_COMPLETION" -> DataResult.success(KuudraRequirement.CODEC);
			case "SKILL" -> DataResult.success(SkillRequirement.CODEC);
			case "SLAYER" -> DataResult.success(SlayerRequirement.CODEC);
			default -> DataResult.error(() -> "Unknown recipe type: " + type);
		});
}
