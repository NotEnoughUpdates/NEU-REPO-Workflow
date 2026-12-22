package me.alex.workflow.utils;

import me.alex.workflow.Main;
import org.jspecify.annotations.Nullable;

import java.io.File;
import java.io.IOException;
import java.nio.file.FileVisitResult;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.SimpleFileVisitor;
import java.nio.file.attribute.BasicFileAttributes;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;

import static me.alex.workflow.Main.LOGGER;
import static me.alex.workflow.Main.REPO_BASE_PATH;

public final class ChangedFiles {
	private static List<File> getAllFiles() {
		try {
			ArrayList<File> files = new ArrayList<>(20_000);
			Files.walkFileTree(Main.REPO_BASE_PATH, Set.of(), 3, new SelectiveFileVisitor(files));
			return files;
		} catch (IOException ex) {
			LOGGER.error("Failed to get changed files!", ex);
		}
		return List.of();
	}

	private static List<File> getPrFiles(@Nullable String org, @Nullable String repo, @Nullable Integer prNum) {
		if (org == null || repo == null || prNum == null) return List.of();
		List<String> files = GitHubApi.getChangedFiles(org, repo, prNum);
		return files.stream().map(REPO_BASE_PATH::resolve).map(Path::toFile).filter(File::exists).toList();
	}

	public static List<File> getChangedFiles() {
		if (GitHubContext.SHA != null && GitHubContext.REPO != null) {
			List<File> changedFiles = getPrFiles(GitHubContext.REPO.ownerName(), GitHubContext.REPO.repoName(), GitHubContext.PULL_NUM);
			if (!changedFiles.isEmpty()) {
				LOGGER.info("Only checking {} changed files...", changedFiles.size());
				return changedFiles;
			}
			LOGGER.info("Failed to get changed files...");
		}
		LOGGER.info("Checking all repo files...");
		return getAllFiles();
	}

	private static class SelectiveFileVisitor extends SimpleFileVisitor<Path> {
		ArrayList<File> files;

		static final Set<String> IGNORED_DIRECTORIES = Set.of(".git");

		public SelectiveFileVisitor(ArrayList<File> files) {
			this.files = files;
		}

		@Override
		public FileVisitResult preVisitDirectory(Path dir, BasicFileAttributes attrs) {
			String directoryName = dir.getFileName().toString();
			if (IGNORED_DIRECTORIES.contains(directoryName))
				return FileVisitResult.SKIP_SUBTREE;
			return FileVisitResult.CONTINUE;
		}

		@Override
		public FileVisitResult visitFile(Path path, BasicFileAttributes attrs) {
			files.add(path.toFile());
			return FileVisitResult.CONTINUE;
		}
	}
}
