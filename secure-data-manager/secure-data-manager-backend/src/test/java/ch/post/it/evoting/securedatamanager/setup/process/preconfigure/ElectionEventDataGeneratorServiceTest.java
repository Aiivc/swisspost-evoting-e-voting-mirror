/*
 * (c) Copyright 2024 Swiss Post Ltd.
 */
package ch.post.it.evoting.securedatamanager.setup.process.preconfigure;

import static ch.post.it.evoting.evotinglibraries.domain.common.Constants.ID_LENGTH;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.when;

import java.io.IOException;
import java.nio.file.Path;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Spy;
import org.mockito.junit.jupiter.MockitoExtension;

import ch.post.it.evoting.cryptoprimitives.math.Alphabet;
import ch.post.it.evoting.cryptoprimitives.math.Base16Alphabet;
import ch.post.it.evoting.cryptoprimitives.math.RandomFactory;
import ch.post.it.evoting.evotinglibraries.domain.validations.FailedValidationException;
import ch.post.it.evoting.securedatamanager.shared.JsonConstants;
import ch.post.it.evoting.securedatamanager.shared.process.ElectionEventRepository;
import ch.post.it.evoting.securedatamanager.shared.process.PathResolver;

@ExtendWith(MockitoExtension.class)
class ElectionEventDataGeneratorServiceTest {
	private static final Alphabet base16Alphabet = Base16Alphabet.getInstance();

	@InjectMocks
	@Spy
	private ElectionEventDataGeneratorService electionEventDataGeneratorService;

	@Mock
	private PathResolver pathResolverMock;

	@Mock
	private Path configPathMock;

	@Mock
	private ElectionEventRepository electionEventRepositoryMock;

	private String electionEventId;

	@Test
	void generateWithIdNull() {
		assertThrows(NullPointerException.class, () -> electionEventDataGeneratorService.generate(null));
	}

	@Test
	void generateWithIdEmpty() {
		electionEventId = "";

		assertThrows(FailedValidationException.class, () -> electionEventDataGeneratorService.generate(electionEventId));
	}

	@Test
	void generateElectionEventNotFound() throws IOException {
		electionEventId = RandomFactory.createRandom().genRandomString(ID_LENGTH, base16Alphabet);

		when(pathResolverMock.resolveConfigPath()).thenReturn(configPathMock);
		doReturn(configPathMock).when(electionEventDataGeneratorService).makePath(configPathMock);
		when(electionEventRepositoryMock.find(electionEventId)).thenReturn(JsonConstants.EMPTY_OBJECT);

		assertFalse(electionEventDataGeneratorService.generate(electionEventId));
	}

}
