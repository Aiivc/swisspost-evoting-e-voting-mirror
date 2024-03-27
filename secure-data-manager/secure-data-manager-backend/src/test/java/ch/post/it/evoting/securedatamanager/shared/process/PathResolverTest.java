/*
 * (c) Copyright 2024 Swiss Post Ltd.
 */
package ch.post.it.evoting.securedatamanager.shared.process;

import static ch.post.it.evoting.evotinglibraries.domain.common.Constants.ID_LENGTH;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.nio.file.Path;
import java.nio.file.Paths;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import ch.post.it.evoting.cryptoprimitives.math.Alphabet;
import ch.post.it.evoting.cryptoprimitives.math.Base16Alphabet;
import ch.post.it.evoting.cryptoprimitives.math.Random;
import ch.post.it.evoting.cryptoprimitives.math.RandomFactory;
import ch.post.it.evoting.securedatamanager.shared.Constants;

class PathResolverTest {
	private static final Random random = RandomFactory.createRandom();
	private static final Alphabet base16Alphabet = Base16Alphabet.getInstance();

	private static final String electionEventId = random.genRandomString(ID_LENGTH, base16Alphabet);
	private static final String ballotId = random.genRandomString(ID_LENGTH, base16Alphabet);
	private static final String ballotBoxId = random.genRandomString(ID_LENGTH, base16Alphabet);

	private static PathResolver pathResolver;

	@BeforeAll
	static void setUpAll(
			@TempDir
			final Path tempDir) throws IOException {

		pathResolver = new PathResolver(tempDir, Path.of(""), Path.of(""), Path.of(""), true, true);
	}

	@Test
	void resolveBallotBoxPath() {
		final Path actualPath = pathResolver.resolveBallotBoxPath(electionEventId, ballotId, ballotBoxId);

		assertNotNull(actualPath);

		final Path endsWithPath = Paths.get(electionEventId,
				Constants.BALLOTS,
				ballotId,
				Constants.BALLOT_BOXES,
				ballotBoxId);

		assertTrue(actualPath.endsWith(endsWithPath));
	}

}
