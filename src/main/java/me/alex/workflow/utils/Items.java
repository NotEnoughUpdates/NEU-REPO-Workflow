package me.alex.workflow.utils;

import it.unimi.dsi.fastutil.objects.Object2ObjectMap;
import it.unimi.dsi.fastutil.objects.Object2ObjectMaps;
import it.unimi.dsi.fastutil.objects.Object2ObjectOpenHashMap;
import it.unimi.dsi.fastutil.objects.ObjectOpenHashSet;
import it.unimi.dsi.fastutil.objects.ObjectSet;
import it.unimi.dsi.fastutil.objects.ObjectSets;
import me.alex.workflow.checks.item.ParseItems;
import net.minecraft.ChatFormatting;
import org.jspecify.annotations.Nullable;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Stream;

import static me.alex.workflow.Main.LOGGER;
import static me.alex.workflow.Main.REPO_BASE_PATH;

public final class Items {
	public static final Object2ObjectMap<String, @Nullable Path> SNBT = Object2ObjectMaps.synchronize(new Object2ObjectOpenHashMap<>(10_000));
	public static final ObjectSet<String> ITEMS = ObjectSets.synchronize(new ObjectOpenHashSet<>());

	public static final Object2ObjectMap<String, @Nullable List<String>> NAME_TO_ITEMS = Object2ObjectMaps.synchronize(new Object2ObjectOpenHashMap<>(10_000));

	public static void init() {
		try (Stream<Path> files = Files.walk(REPO_BASE_PATH.resolve("items"), 1)) {
			files.forEach(path -> {
				String itemName = path.getFileName().toString().replace(".json", "");
				ITEMS.add(itemName);
			});
		} catch (IOException ex) {
			LOGGER.error("Failed to generate the list of all items!", ex);
			throw new RuntimeException(ex);
		}

		try (Stream<Path> files = Files.walk(REPO_BASE_PATH.resolve("itemsOverlay"), 2)) {
			files.forEach(path -> {
				String itemName = path.getFileName().toString().replace(".snbt", "");
				SNBT.put(itemName, path);
			});
		} catch (IOException ex) {
			LOGGER.error("Failed to generate the list of all item overlays!", ex);
			throw new RuntimeException(ex);
		}
	}

	public static void initNameMap() {
		try (Stream<Path> files = Files.walk(REPO_BASE_PATH.resolve("items"), 1)) {
			files.forEach(path -> {
				String itemName = path.getFileName().toString().replace(".json", "");
				ITEMS.add(itemName);

				try {
					var item = FileUtils.readJsonFile(path, ParseItems.Item.CODEC);
					String cleanName = ChatFormatting.stripFormatting(item.displayName());
					NAME_TO_ITEMS.computeIfAbsent(cleanName, _ -> new ArrayList<>()).add(item.internalName());
				} catch (Exception _) {
				}
			});
		} catch (IOException ex) {
			LOGGER.error("Failed to generate the list of all items!", ex);
			throw new RuntimeException(ex);
		}
	}
}
