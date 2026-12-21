package me.alex.workflow.utils.recipe;

import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;

import java.util.List;
import java.util.function.Consumer;

public interface Recipe {
	String getType();

	List<String> getInputs();

	List<String> getOutputs();

	Codec<? extends Recipe> RECIPE_DISPATCH = Codec.STRING.partialDispatch("type",
		recipe -> DataResult.success(recipe.getType()),
		type -> switch (type) {
			case "anvil" -> DataResult.success(AnvilRecipe.CODEC);
			case "crafting" -> DataResult.success(CraftingRecipe.CODEC);
			case "drops" -> DataResult.success(MobDropRecipe.CODEC);
			case "forge" -> DataResult.success(ForgeRecipe.CODEC);
			case "katgrade" -> DataResult.success(KatUpgradeRecipe.CODEC);
			case "npc_shop" -> DataResult.success(NpcShopRecipe.CODEC);
			case "trade" -> DataResult.success(TradeRecipe.CODEC);
			default -> DataResult.error(() -> "Unknown recipe type: " + type);
		});

	default boolean check(Consumer<String> errorCallback) {
		return true;
	}
}
