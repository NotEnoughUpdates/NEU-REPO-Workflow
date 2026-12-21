package me.alex.workflow.checks.constants;

import com.google.gson.JsonElement;
import com.google.gson.JsonParser;
import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.JavaOps;
import com.mojang.serialization.JsonOps;
import me.alex.workflow.checks.AbstractCheck;
import org.joml.Vector3i;

import java.io.BufferedReader;
import java.io.File;
import java.nio.file.Files;
import java.util.List;
import java.util.Map;
import java.util.regex.Pattern;

import static me.alex.workflow.Main.LOGGER;

public class CheckFairySouls implements AbstractCheck {
	final String name = "Fairy Souls";
	final int MISC_SOUL_COUNT = 17 + 1; // Misc. + Rift

	@Override
	public String getName() {
		return name;
	}

	@Override
	public List<Pattern> getFilePatterns() {
		return List.of(
			Pattern.compile("constants/fairy_souls.json")
		);
	}

	@Override
	public boolean checkFile(File file) {
		Map<String, List<String>> fairySouls;
		int maxSouls;
		try {
			BufferedReader reader = Files.newBufferedReader(file.toPath());
			JsonElement jsonElement = JsonParser.parseReader(reader);
			maxSouls = jsonElement.getAsJsonObject().get("Max Souls").getAsInt();
			fairySouls = Codec.unboundedMap(Codec.STRING, Codec.STRING.listOf()).parse(JsonOps.INSTANCE, jsonElement)
				.getPartialOrThrow();
		} catch (Exception ex) {
			LOGGER.error("Failed to load item to check pet numbers!", ex);
			return false;
		}

		boolean hasIssues = false;
		int count = 0;

		for (String location : fairySouls.keySet()) {
			List<String> souls = fairySouls.get(location);
			for (String soul : souls) {
				DataResult<Vector3i> res = COORDINATE_CODEC.parse(JavaOps.INSTANCE, soul);
				if (res.error().isPresent()) {
					logFileIssue(file, "Invalid Fairy Soul Coordinate",
						"Location: %s".formatted(location),
						"Details: %s".formatted(res.error().get().message()));
					hasIssues = true;
				}
				count += 1;
			}
		}

		if (count != maxSouls - MISC_SOUL_COUNT) {
			logFileIssue(file, "Inaccurate Max Soul Count",
				"Max Fairy Souls: %s".formatted(maxSouls),
				"Max Fairy Souls (excl. Misc): %s".formatted(maxSouls - MISC_SOUL_COUNT),
				"Counted Fairy Soul: %s".formatted(count)
			);
			hasIssues = true;
		}

		return !hasIssues;
	}

	Codec<Vector3i> COORDINATE_CODEC = Codec.STRING.flatXmap(
		input -> {
			String[] parts = input.split(",");
			if (parts.length != 3) return DataResult.error(() -> "Invalid coordinate format: " + input);
			int x, y, z;
			try {
				x = Integer.parseInt(parts[0]);
				y = Integer.parseInt(parts[1]);
				z = Integer.parseInt(parts[2]);
			} catch (Exception ex) {
				return DataResult.error(() -> "Invalid coordinate numeral: " + ex);
			}
			return DataResult.success(new Vector3i(x, y, z));
		},
		coords -> DataResult.success("%s,%s,%s".formatted(coords.x, coords.y, coords.z))
	);
}
