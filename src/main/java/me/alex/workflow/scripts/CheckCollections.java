package me.alex.workflow.scripts;

import me.alex.workflow.checks.item.ParseItems;
import me.alex.workflow.utils.CheckSummary;
import me.alex.workflow.utils.FileUtils;
import me.alex.workflow.utils.HypixelApi;
import me.alex.workflow.utils.Items;
import me.alex.workflow.utils.api.Collection;
import me.alex.workflow.utils.api.CollectionTier;
import me.alex.workflow.utils.api.CollectionsResponse;

import java.nio.file.Path;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import static me.alex.workflow.Main.LOGGER;
import static me.alex.workflow.Main.REPO_BASE_PATH;

public class CheckCollections {
	public static Pattern RECIPE_UNLOCK_PATTERN = Pattern.compile("(?:Forge)? Recipe$");

	static void ensureHasRecipe(String itemName, String collectionName, int tierNum, String unlock) {
		if (itemName.contains("Potion")) return;

		List<String> possibleItems = Items.NAME_TO_ITEMS.get(itemName);
		if (possibleItems == null || possibleItems.isEmpty()) return;

		Path itemPath = REPO_BASE_PATH;
		for (String internalName : possibleItems) {
			itemPath = REPO_BASE_PATH.resolve("items").resolve(internalName + ".json");

			ParseItems.Item item;
			try {
				item = FileUtils.readJsonFile(itemPath, ParseItems.Item.CODEC);
			} catch (Exception _) {
				LOGGER.error("Failed to parse item {}", internalName);
				return;
			}
			if (item.recipes().isPresent() || item.recipe().isPresent()) return;
		}
		CheckSummary.addFileIssue(itemPath.toFile(), "Check Collections", "Item has no recipes!",
			"Collection: %s %s".formatted(collectionName, tierNum), "Unlock: %s".formatted(unlock),
			"Possible Items: %s".formatted(possibleItems.size()));
	}

	static void checkCollection(Collection collection) {
		for (CollectionTier tier : collection.tiers()) {
			for (String unlock : tier.unlocks()) {
				Matcher matcher = RECIPE_UNLOCK_PATTERN.matcher(unlock);
				if (matcher.find()) {
					String itemName = matcher.replaceAll("");
					ensureHasRecipe(itemName, collection.name(), tier.tier(), unlock);
				}
			}
		}
	}

	static void checkCollections(CollectionsResponse response) {
		response.collections().values().forEach(collection ->
			collection.collectionItems().values().forEach(
				CheckCollections::checkCollection
			)
		);
	}

	static void main() {
		LOGGER.info("Initializing...");
		Items.initNameMap();
		LOGGER.info("Getting collections...");
		CollectionsResponse collectionsResponse = HypixelApi.getCollections();
		if (collectionsResponse == null) return;
		LOGGER.info("Num Collection Skills: {}", collectionsResponse.collections().size());
		checkCollections(collectionsResponse);
		LOGGER.info("Done checking...");
		CheckSummary.addSummary();
	}
}
