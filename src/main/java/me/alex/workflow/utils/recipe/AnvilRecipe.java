package me.alex.workflow.utils.recipe;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

import java.util.List;

public record AnvilRecipe(String base, String input, String output) implements Recipe {
	public static final MapCodec<AnvilRecipe> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
		Codec.STRING.fieldOf("base").forGetter(AnvilRecipe::base),
		Codec.STRING.fieldOf("input").forGetter(AnvilRecipe::input),
		Codec.STRING.fieldOf("output").forGetter(AnvilRecipe::output)
	).apply(instance, AnvilRecipe::new));

	@Override
	public String getType() {
		return "anvil";
	}

	@Override
	public List<String> getInputs() {
		return List.of(base, input);
	}

	@Override
	public List<String> getOutputs() {
		return List.of(output);
	}
}
