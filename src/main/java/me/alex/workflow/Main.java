package me.alex.workflow;

import com.mojang.logging.LogUtils;
import me.alex.workflow.checks.AbstractCheck;
import me.alex.workflow.checks.ParseJSON;
import me.alex.workflow.checks.ParseSNBT;
import me.alex.workflow.checks.RedundantSNBT;
import me.alex.workflow.checks.constants.CheckAbiphone;
import me.alex.workflow.checks.constants.CheckAttributes;
import me.alex.workflow.checks.constants.CheckBazaarStocks;
import me.alex.workflow.checks.constants.CheckFairySouls;
import me.alex.workflow.checks.constants.CheckParents;
import me.alex.workflow.checks.constants.CheckPetNums;
import me.alex.workflow.checks.constants.CheckSacks;
import me.alex.workflow.checks.item.ParseItems;
import me.alex.workflow.utils.ChangedFiles;
import me.alex.workflow.utils.CheckSummary;
import me.alex.workflow.utils.Items;
import org.slf4j.Logger;

import java.io.File;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.regex.Pattern;

public final class Main {
	public static final Logger LOGGER = LogUtils.getLogger();
	public static final Path REPO_BASE_PATH = Path.of(System.getenv("REPO_BASE_PATH"));
	public static final ExecutorService EXECUTOR = Executors.newVirtualThreadPerTaskExecutor();

	public static final AtomicBoolean ERRORS_DETECTED = new AtomicBoolean(false);

	static final AbstractCheck[] CHECKS = new AbstractCheck[]{
		new ParseSNBT(),
		new ParseJSON(),
		new ParseItems(),
		new RedundantSNBT(),
		new CheckParents(),
		new CheckPetNums(),
		new CheckAttributes(),
		new CheckBazaarStocks(),
		new CheckFairySouls(),
		new CheckSacks(),
		new CheckAbiphone(),
	};

	static boolean fileMatches(File file, List<Pattern> patterns) {
		String filePath = REPO_BASE_PATH.relativize(file.toPath()).toString().replace("\\", "/");
		return patterns.stream().anyMatch(p -> p.matcher(filePath).matches());
	}

	static void checkFiles() {
		List<File> changedFiles = ChangedFiles.getChangedFiles();
		if (changedFiles.isEmpty()) return;
		List<CompletableFuture<Void>> tasks = new ArrayList<>();
		for (AbstractCheck check : CHECKS) {
			tasks.add(CompletableFuture.runAsync(() -> {
				LOGGER.info("{}: Getting files...", check.getName());
				List<File> matchingFiles = changedFiles.stream().filter(file ->
					fileMatches(file, check.getFilePatterns())
				).toList();
				if (matchingFiles.isEmpty()) {
					LOGGER.info("{}: No matching files found!", check.getName());
					return;
				}
				LOGGER.info("{}: Starting check...", check.getName());
				boolean bl = check.checkFiles(matchingFiles);
				if (!bl) ERRORS_DETECTED.set(true);
				LOGGER.info("{}: Done with check, success: {}", check.getName(), bl);
			}, EXECUTOR));
		}
		CompletableFuture.allOf(tasks.toArray(CompletableFuture[]::new)).join();
	}

	static void main() {
		LOGGER.info("Initializing...");
		Items.init();
		LOGGER.info("Done initializing!");
		LOGGER.info("Starting checks...");
		checkFiles();
		LOGGER.info("Done checking!");
		CheckSummary.addSummary();
		if (ERRORS_DETECTED.get()) System.exit(1);
	}
}
