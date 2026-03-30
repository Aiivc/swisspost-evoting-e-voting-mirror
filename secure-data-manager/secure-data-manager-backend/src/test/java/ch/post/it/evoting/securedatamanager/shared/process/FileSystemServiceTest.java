/*
 * (c) Copyright 2026 Swiss Post Ltd.
 */
package ch.post.it.evoting.securedatamanager.shared.process;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.regex.Pattern;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import ch.post.it.evoting.cryptoprimitives.collection.ImmutableList;

class FileSystemServiceTest {

	private FileSystemService fileSystemService;

	@TempDir
	private Path tempDir;

	@BeforeEach
	void setUp() {
		fileSystemService = new FileSystemService();
	}

	@Test
	void getEligibleFilesWithMatchingPattern() throws IOException {
		// given
		final Path dir1 = tempDir.resolve("dir1");
		final Path dir2 = tempDir.resolve("dir2");
		Files.createDirectories(dir1);
		Files.createDirectories(dir2);

		Files.createFile(dir1.resolve("test1.txt"));
		Files.createFile(dir1.resolve("test2.txt"));
		Files.createFile(dir2.resolve("data.json"));
		Files.createFile(tempDir.resolve("root.xml"));

		final Pattern pattern = Pattern.compile(".*\\.txt");

		// when
		final ImmutableList<Path> eligibleFiles = fileSystemService.getEligibleFiles(tempDir, pattern);

		// then
		assertEquals(2, eligibleFiles.size());
		assertTrue(eligibleFiles.stream().allMatch(path -> path.toString().endsWith(".txt")));
	}

	@Test
	void getEligibleFilesWithNoMatches() throws IOException {
		// given
		final Path dir1 = tempDir.resolve("dir1");
		Files.createDirectories(dir1);
		Files.createFile(dir1.resolve("test.txt"));

		final Pattern pattern = Pattern.compile(".*\\.json");

		// when
		final ImmutableList<Path> eligibleFiles = fileSystemService.getEligibleFiles(tempDir, pattern);

		// then
		assertTrue(eligibleFiles.isEmpty());
	}

	@Test
	void getEligibleFilesWithComplexPattern() throws IOException {
		// given
		final Path electionEvent = tempDir.resolve("electionEventId");
		final Path online = electionEvent.resolve("ONLINE");
		final Path ballotBox = online.resolve("ballotBoxId");
		Files.createDirectories(ballotBox);

		Files.createFile(ballotBox.resolve("ballotBox.json"));
		Files.createFile(ballotBox.resolve("ballotBox.metadata"));
		Files.createFile(online.resolve("data.csv"));

		final Pattern pattern = Pattern.compile("electionEventId/ONLINE/.*/ballotBox\\.json");

		// when
		final ImmutableList<Path> eligibleFiles = fileSystemService.getEligibleFiles(tempDir, pattern);

		// then
		assertEquals(1, eligibleFiles.size());
		assertTrue(eligibleFiles.getFirst().toString().replace('\\', '/').endsWith("electionEventId/ONLINE/ballotBoxId/ballotBox.json"));
	}

	@Test
	void getEligibleFilesRespectsMaxDepth() throws IOException {
		// given
		Path currentDir = tempDir;
		for (int i = 0; i < FileSystemService.MAX_DEPTH + 2; i++) {
			currentDir = currentDir.resolve("level" + i);
			Files.createDirectories(currentDir);
			Files.createFile(currentDir.resolve("file" + i + ".txt"));
		}

		final Pattern pattern = Pattern.compile(".*\\.txt");

		// when
		final ImmutableList<Path> eligibleFiles = fileSystemService.getEligibleFiles(tempDir, pattern);

		// then
		// Should find files up to MAX_DEPTH levels deep only
		assertTrue(eligibleFiles.size() <= FileSystemService.MAX_DEPTH + 1);
	}

	@Test
	void getEligibleFilesWithWindowsPathSeparators() throws IOException {
		// given
		final Path dir1 = tempDir.resolve("dir1");
		final Path subDir = dir1.resolve("subDir");
		Files.createDirectories(subDir);
		Files.createFile(subDir.resolve("test.txt"));

		// Pattern uses Unix-style separators (as per separatorsToUnix method)
		final Pattern pattern = Pattern.compile("dir1/subDir/test\\.txt");

		// when
		final ImmutableList<Path> eligibleFiles = fileSystemService.getEligibleFiles(tempDir, pattern);

		// then
		assertEquals(1, eligibleFiles.size());
	}

	@Test
	void getEligibleFilesThrowsExceptionWhenDirectoryIsNull() {
		// given
		final Pattern pattern = Pattern.compile(".*");

		// when / then
		assertThrows(NullPointerException.class, () -> fileSystemService.getEligibleFiles(null, pattern));
	}

	@Test
	void getEligibleFilesThrowsExceptionWhenPatternIsNull() {
		// when / then
		assertThrows(NullPointerException.class, () -> fileSystemService.getEligibleFiles(tempDir, null));
	}

	@Test
	void copyFileSuccessfully() throws IOException {
		// given
		final Path sourceFile = tempDir.resolve("source.txt");
		final Path targetDir = tempDir.resolve("target");
		final Path targetFile = targetDir.resolve("source.txt");

		Files.createFile(sourceFile);
		Files.writeString(sourceFile, "Test content");
		Files.createDirectories(targetDir);

		// when
		fileSystemService.copyFile().accept(sourceFile, targetFile);

		// then
		assertTrue(Files.exists(targetFile));
		assertEquals("Test content", Files.readString(targetFile));
	}

	@Test
	void copyFileCreatesParentDirectories() throws IOException {
		// given
		final Path sourceFile = tempDir.resolve("source.txt");
		final Path targetFile = tempDir.resolve("nested/dir/target.txt");

		Files.createFile(sourceFile);
		Files.writeString(sourceFile, "Test content");

		// when
		fileSystemService.copyFile().accept(sourceFile, targetFile);

		// then
		assertTrue(Files.exists(targetFile));
		assertTrue(Files.exists(targetFile.getParent()));
		assertEquals("Test content", Files.readString(targetFile));
	}

	@Test
	void copyFileIfNotExistCopiesWhenTargetDoesNotExist() throws IOException {
		// given
		final Path sourceFile = tempDir.resolve("source.txt");
		final Path targetDir = tempDir.resolve("target");
		final Path targetFile = targetDir.resolve("source.txt");

		Files.createFile(sourceFile);
		Files.writeString(sourceFile, "Test content");
		Files.createDirectories(targetDir);

		// when
		fileSystemService.copyFileIfNotExist().accept(sourceFile, targetFile);

		// then
		assertTrue(Files.exists(targetFile));
		assertEquals("Test content", Files.readString(targetFile));
	}

	@Test
	void copyFileIfNotExistDoesNotCopyWhenTargetExists() throws IOException {
		// given
		final Path sourceFile = tempDir.resolve("source.txt");
		final Path targetFile = tempDir.resolve("target.txt");

		Files.createFile(sourceFile);
		Files.writeString(sourceFile, "Source content");

		Files.createFile(targetFile);
		Files.writeString(targetFile, "Target content");

		// when
		fileSystemService.copyFileIfNotExist().accept(sourceFile, targetFile);

		// then
		assertTrue(Files.exists(targetFile));
		assertEquals("Target content", Files.readString(targetFile));
	}

	@Test
	void copyFileOverwritesExistingFile() throws IOException {
		// given
		final Path sourceFile = tempDir.resolve("source.txt");
		final Path targetFile = tempDir.resolve("target.txt");

		Files.createFile(sourceFile);
		Files.writeString(sourceFile, "New content");

		Files.createFile(targetFile);
		Files.writeString(targetFile, "Old content");

		// when
		fileSystemService.copyFile().accept(sourceFile, targetFile);

		// then
		assertTrue(Files.exists(targetFile));
		assertEquals("New content", Files.readString(targetFile));
	}

	@Test
	void createTemporaryDirectorySuccessfully() {
		// when
		final Path tempDirectory = fileSystemService.createTemporaryDirectory();

		// then
		assertTrue(Files.exists(tempDirectory));
		assertTrue(Files.isDirectory(tempDirectory));

		// cleanup
		fileSystemService.deleteDirectory(tempDirectory);
	}

	@Test
	void deleteDirectorySuccessfully() throws IOException {
		// given
		final Path directory = tempDir.resolve("toDelete");
		final Path subDir = directory.resolve("subDir");
		Files.createDirectories(subDir);
		Files.createFile(subDir.resolve("file.txt"));
		Files.createFile(directory.resolve("rootFile.txt"));

		// when
		fileSystemService.deleteDirectory(directory);

		// then
		assertFalse(Files.exists(directory));
	}

	@Test
	void deleteDirectoryDoesNotThrowForNonExistentDirectory() {
		// given
		final Path nonExistentDir = tempDir.resolve("nonExistent");

		// when / then
		assertDoesNotThrow(() -> fileSystemService.deleteDirectory(nonExistentDir));
	}
}
