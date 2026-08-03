/*
 * (c) Copyright 2026 Swiss Post Ltd.
 */
package ch.post.it.evoting.securedatamanager.shared.process;

import static ch.post.it.evoting.cryptoprimitives.collection.ImmutableList.toImmutableList;
import static com.google.common.base.Preconditions.checkNotNull;
import static java.lang.String.format;

import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.UUID;
import java.util.function.BiConsumer;
import java.util.regex.Pattern;
import java.util.stream.Stream;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.util.FileSystemUtils;

import ch.post.it.evoting.cryptoprimitives.collection.ImmutableList;

/**
 * This class provides utility methods to interact with the file system for the import, export and collection of SDM files.
 */
@Service
public class FileSystemService {

	private static final Logger LOGGER = LoggerFactory.getLogger(FileSystemService.class);

	// Enough to reach the end of SDM structure while preventing wasting time in incorrect deep tree.
	public static final int MAX_DEPTH = 10;

	/**
	 * Get the list of files in a directory that match a given pattern. The search is performed recursively up to a maximum depth defined by
	 * {@link FileSystemService#MAX_DEPTH}.
	 *
	 * @param directory the path to the directory to search. Must not be null.
	 * @param pattern   the regular expression pattern to match the file paths against. Must not be null.
	 * @return an immutable list of paths to the files that match the given pattern, relative to the provided directory.
	 * @throws UncheckedIOException if an I/O error occurs while accessing the file system.
	 */
	public ImmutableList<Path> getEligibleFiles(final Path directory, final Pattern pattern) {
		checkNotNull(directory);
		checkNotNull(pattern);

		LOGGER.info("Eligible files. [pattern: {}]", pattern);

		try (final Stream<Path> paths = Files.find(directory, MAX_DEPTH,
				(path, basicFileAttributes) -> pattern.matcher(separatorsToUnix(directory.relativize(path).toString())).matches())) {

			return paths
					.map(directory::relativize)
					.collect(toImmutableList());

		} catch (final IOException e) {
			throw new UncheckedIOException("Cannot retrieve the list of file to import/export.", e);
		}
	}

	/**
	 * Copy a file from a source path to a target path if the target file does not exist. The parent directories of the target path are created if
	 * they do not exist. If the source file is a symbolic link, an IllegalStateException is thrown to prevent potential security issues.
	 *
	 * @return a BiConsumer that performs the file copy operation if the target file does not exist.
	 * @throws UncheckedIOException  if an I/O error occurs during the copy operation.
	 * @throws IllegalStateException if the source file is a symbolic link.
	 */
	public BiConsumer<Path, Path> copyFileIfNotExist() {
		return (final Path source, final Path target) -> {
			if (Files.notExists(target)) {
				copyFile().accept(source, target);
			} else {
				LOGGER.debug("Do not copy file, the file already exists and override is disabled. [source:{}, target:{}]", source, target);
			}
		};
	}

	/**
	 * Copy a file from a source path to a target path. The parent directories of the target path are created if they do not exist. If the source file
	 * is a symbolic link, an IllegalStateException is thrown to prevent potential security issues.
	 *
	 * @return a BiConsumer that performs the file copy operation.
	 * @throws UncheckedIOException  if an I/O error occurs during the copy operation.
	 * @throws IllegalStateException if the source file is a symbolic link.
	 */
	public BiConsumer<Path, Path> copyFile() {
		return (final Path source, final Path target) -> {
			try {
				if (Files.isSymbolicLink(source)) {
					throw new IllegalStateException(format("The source is a symbolic link. Aborting copy. [source:%s, target: %s]", source, target));
				}
				Files.createDirectories(target.getParent());
				try (final InputStream sourceStream = Files.newInputStream(source);
						final FileOutputStream targetStream = new FileOutputStream(target.toFile())) {
					sourceStream.transferTo(targetStream);
					targetStream.getFD().sync();
				}
			} catch (final IOException e) {
				throw new UncheckedIOException(format("File copy failed. [source: %s, target: %s]", source, target), e);
			}
		};
	}

	/**
	 * Create a temporary directory with a random UUID as name, used immediately, and must be deleted after processing. The directory is created in
	 * the default temporary-file directory.
	 *
	 * @return the path to the created temporary directory.
	 * @throws UncheckedIOException if an I/O error occurs or the temporary-file directory does not exist.
	 * @see Files#createTempDirectory
	 */
	@SuppressWarnings("java:S5443")
	public Path createTemporaryDirectory() {
		try {
			final Path temporaryDirectory = Files.createTempDirectory(UUID.randomUUID().toString()).toAbsolutePath();

			LOGGER.info("Temporary directory created. [path: {}]", temporaryDirectory);

			return temporaryDirectory;
		} catch (final IOException e) {
			throw new UncheckedIOException("Unable to create temporary directory.", e);
		}
	}

	/**
	 * Delete a directory and all its content.
	 *
	 * @param directory the path to the directory to delete. Must not be null.
	 * @throws UncheckedIOException if an I/O error occurs during deletion.
	 * @see FileSystemUtils#deleteRecursively
	 */
	public void deleteDirectory(final Path directory) {
		try {
			FileSystemUtils.deleteRecursively(directory);
		} catch (final IOException _) {
			LOGGER.warn("Fail to remove temporary directory. [directory: {}]", directory);
		}
	}

	private String separatorsToUnix(final String path) {
		return path == null ? null : path.replace('\\', '/');
	}
}
