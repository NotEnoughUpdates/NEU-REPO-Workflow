package me.alex.workflow.scripts;

import me.alex.workflow.checks.item.ParseItems;
import me.alex.workflow.utils.CheckSummary;
import me.alex.workflow.utils.FileUtils;
import me.alex.workflow.utils.HypixelApi;
import me.alex.workflow.utils.Items;
import me.alex.workflow.utils.api.Item;
import me.alex.workflow.utils.api.ItemsResponse;
import me.alex.workflow.utils.api.requirements.Requirement;
import net.minecraft.ChatFormatting;

import java.io.File;
import java.nio.file.Path;
import java.util.Optional;
import java.util.Set;
import java.util.regex.Pattern;

import static me.alex.workflow.Main.LOGGER;
import static me.alex.workflow.Main.REPO_BASE_PATH;

public final class CheckItems {
	static Pattern COLOR_PATTERN = Pattern.compile("%%\\w+%%");
	static Set<String> IGNORED_NAME_ISSUES = Set.of("NEW_YEAR_CAKE", "SPOOKY_PIE", "EXTREME_BINGO_CARD",
		"DEAD_CAT_FOOD", "CAKE_SOUL", "DEAD_CAT_DETECTOR", "DUNGEON_LORE_PAPER", "CARROT_COLORED_VINYL_SET",
		"SAPPHIRE_CRYSTAL", "SKYBLOCK_MENU", "CANDY_CANE_CHAIR", "BIRCH_GENERATOR_12", "SHINY_RELIC");

	static String stripColor(String text) {
		return COLOR_PATTERN.matcher(text).replaceAll("");
	}

	static void checkName(Data data) {
		String apiDisplayName = stripColor(ChatFormatting.stripFormatting(data.apiItem.name()));
		String neuDisplayName = ChatFormatting.stripFormatting(data.neuItem.displayName());
		if (!neuDisplayName.equals(apiDisplayName)) {
			if (neuDisplayName.contains("\uE068")) return;
			if (neuDisplayName.contains("Skin") || neuDisplayName.contains("Gemstone")) return;
			if (IGNORED_NAME_ISSUES.contains(data.apiItem.id())) return;
			CheckSummary.addFileIssue(data.file, "Display Name", "Display names do not match",
				"NEU Name: %s".formatted(neuDisplayName),
				"API Name: %s".formatted(apiDisplayName)
			);
		}
	}

	static void checkRequirements(Data data) {
		if (data.apiItem.requirements().isEmpty()) return;
		data.apiItem.requirements().get().forEach(req -> {
			Optional<? extends Requirement> requirementOpt = Requirement.DISPATCH.parse(req).resultOrPartial();
			if (requirementOpt.isEmpty()) return;
			Requirement requirement = requirementOpt.get();
			if (requirement.isIgnoredItem(data.apiItem)) return;
			boolean bl = requirement.containsExpectedLines(data.neuItem.lore());
			if (!bl) {
				CheckSummary.addFileIssue(data.file, "Requirements", "Requirement not found",
					"Requirement: %s".formatted(requirement.getType()),
					"Expected Line: %s".formatted(requirement.getExpectedLine())
				);
			}
		});
	}

	static void checkItemModel(Data data) {
		String apiItemModel;
		if (data.apiItem.itemModel().isPresent()) {
			apiItemModel = data.apiItem.itemModel().get();
		} else {
			if (data.apiItem.skin().isEmpty()) return;
			apiItemModel = "minecraft:player_head";
		}
		String neuItemModel = data.neuItem.nbtTag().getStringOr("ItemModel", "");
		if (neuItemModel.isEmpty()) return;
		if (neuItemModel.equals(apiItemModel)) return;
		CheckSummary.addFileIssue(data.file, "Item Model", "Item Model Does Not Match",
			"Expected Item Model: %s".formatted(apiItemModel),
			"Item Model: %s".formatted(neuItemModel)
		);
	}

	static void checkItem(Item apiItem) {
		String cleanId = apiItem.id().replace(":", "-");
		Path itemPath = REPO_BASE_PATH.resolve("items").resolve(cleanId + ".json");
		if (!itemPath.toFile().exists()) return;

		ParseItems.Item item;
		try {
			item = FileUtils.readJsonFile(itemPath, ParseItems.Item.CODEC);
		} catch (Exception _) {
			LOGGER.error("Failed to parse item {}", apiItem.id());
			return;
		}

		Data data = new Data(apiItem, item, itemPath.toFile());
		checkName(data);
		checkRequirements(data);
		checkItemModel(data);
	}

	static void checkItems(ItemsResponse response) {
		response.items().forEach(CheckItems::checkItem);
	}

	static void main() {
		LOGGER.info("Initializing...");
		Items.initNameMap();
		LOGGER.info("Getting items...");
		ItemsResponse itemsResponse = HypixelApi.getItems();
		if (itemsResponse == null) return;
		LOGGER.info("Num Items: {}", itemsResponse.items().size());
		checkItems(itemsResponse);
		LOGGER.info("Done checking...");
		CheckSummary.addSummary();
	}

	record Data(Item apiItem, ParseItems.Item neuItem, File file) {
	}
}
