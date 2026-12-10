package me.alex.workflow.checks.item;

import com.mojang.serialization.DataResult;
import me.alex.workflow.checks.CheckData;
import me.alex.workflow.checks.ChildCheck;
import me.alex.workflow.utils.Items;
import me.alex.workflow.utils.recipe.LegacyRecipe;
import me.alex.workflow.utils.recipe.Recipe;

import java.io.File;
import java.util.HashSet;
import java.util.Set;

public class CheckItemRecipes implements ChildCheck<ParseItems.Item> {
	final String name = "Check Item Recipes";

	@Override
	public String getName() {
		return name;
	}

	public boolean checkIngredient(File file, String recipeItem) {
		if (recipeItem.isEmpty()) return true;
		String[] parts = recipeItem.split(":", 2);
		if (!checkItemExists(file, parts[0])) return false;
		if (parts.length != 2) return true;
		return checkItemQuantity(file, parts[1]);
	}

	public boolean checkItemExists(File file, String itemId) {
		if (itemId.equals("SKYBLOCK_COIN")) return true;
		boolean bl = Items.ITEMS.contains(itemId);
		if (!bl) logFileIssue(file, "Item `%s` in recipe does not exist!".formatted(itemId));
		return bl;
	}

	public boolean checkItemQuantity(File file, String quantity) {
		try {
			Float.parseFloat(quantity);
			return true;
		} catch (NumberFormatException e) {
			logFileIssue(file, "Quantity `%s` in recipe is not an integer or float!".formatted(quantity));
			return false;
		}
	}

	@Override
	public boolean checkData(CheckData<ParseItems.Item> checkData) {
		var data = checkData.data();
		if (data.recipe().isPresent()) {
			DataResult<LegacyRecipe> recipe = LegacyRecipe.CODEC.parse(data.recipe().get());
			if (recipe.error().isPresent()) {
				logFileIssue(checkData.file(), "Failed to parse legacy recipe: %s".formatted(recipe.error().get()));
				return false;
			}
			var inputError = recipe.getOrThrow().getInputs().stream().filter(s -> !s.isEmpty())
				.map(s -> checkIngredient(checkData.file(), s)).filter(bl -> !bl).findFirst();
			if (inputError.isPresent()) return false;
		}

		if (data.recipes().isPresent()) {
			var recipes = data.recipes().get();
			Set<Integer> knownRecipes = new HashSet<>();
			for (var recipeDynamic : recipes) {
				DataResult<? extends Recipe> result = Recipe.RECIPE_DISPATCH.parse(recipeDynamic);
				if (result.error().isPresent()) {
					logFileIssue(checkData.file(), "Failed to parse recipe: %s".formatted(result.error().get()));
					return false;
				}
				Recipe recipe = result.getOrThrow();
				var inserted = knownRecipes.add(recipe.hashCode());
				if (!inserted) {
					logFileIssue(checkData.file(), "Contains duplicate recipe: %s".formatted(recipe.toString()));
					return false;
				}

				var inputError = recipe.getInputs().stream().filter(s -> !s.isEmpty())
					.map(s -> checkIngredient(checkData.file(), s)).filter(bl -> !bl).findFirst();
				if (inputError.isPresent()) return false;

				var outputError = recipe.getOutputs().stream().map(s -> checkIngredient(checkData.file(), s))
					.filter(bl -> !bl).findFirst();
				if (outputError.isPresent()) return false;

				if (!recipe.check(str -> logFileIssue(checkData.file(), "Recipe Issue", str))) return false;
			}
		}

		return true;
	}
}
