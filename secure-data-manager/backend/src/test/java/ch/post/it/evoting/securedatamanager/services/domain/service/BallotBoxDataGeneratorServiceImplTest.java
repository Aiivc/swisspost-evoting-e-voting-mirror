/*
 * Copyright 2022 by Swiss Post, Information Technology
 */
package ch.post.it.evoting.securedatamanager.services.domain.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import java.io.IOException;
import java.io.UnsupportedEncodingException;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.nio.file.Path;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.io.TempDir;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Spy;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

import ch.post.it.evoting.securedatamanager.commons.PathResolver;
import ch.post.it.evoting.securedatamanager.config.engine.commands.api.output.BallotBoxesServiceOutput;
import ch.post.it.evoting.securedatamanager.config.engine.commands.ballotbox.BallotBoxGenerator;
import ch.post.it.evoting.securedatamanager.config.engine.commands.ballotbox.BallotBoxHolderInitializer;
import ch.post.it.evoting.securedatamanager.config.engine.commands.ballotbox.BallotBoxParametersHolder;
import ch.post.it.evoting.securedatamanager.services.domain.model.generator.DataGeneratorResponse;
import ch.post.it.evoting.securedatamanager.services.domain.service.impl.BallotBoxParametersHolderAdapter;
import ch.post.it.evoting.securedatamanager.services.domain.service.utils.SystemTenantPublicKeyLoader;
import ch.post.it.evoting.securedatamanager.services.infrastructure.JsonConstants;
import ch.post.it.evoting.securedatamanager.services.infrastructure.ballotbox.BallotBoxRepository;
import ch.post.it.evoting.securedatamanager.services.infrastructure.electionevent.ElectionEventRepository;

@ExtendWith(MockitoExtension.class)
class BallotBoxDataGeneratorServiceImplTest {

	@InjectMocks
	@Spy
	private BallotBoxDataGeneratorService ballotBoxDataGeneratorService;

	@Mock
	private BallotBoxRepository ballotBoxRepositoryMock;

	@Mock
	private ElectionEventRepository electionEventRepository;

	@Mock
	private PathResolver pathResolverMock;

	@Mock
	private SystemTenantPublicKeyLoader systemTenantPublicKeyLoaderMock;

	@Mock
	private Path pathMock;

	@Mock
	private Path configPathMock;

	@Mock
	private BallotBoxParametersHolderAdapter ballotBoxParametersHolderAdapterMock;

	@Mock
	private BallotBoxHolderInitializer ballotBoxHolderInitializerMock;

	@Mock
	private BallotBoxGenerator ballotBoxGeneratorMock;

	@TempDir
	static Path temporaryFolder;

	@Test
	void generateWithIdNull() throws IOException {
		final String ballotBoxId = null;
		final String electionEventId = null;
		DataGeneratorResponse result = ballotBoxDataGeneratorService.generate(ballotBoxId, electionEventId);
		assertFalse(result.isSuccessful());
	}

	@Test
	void generateWithIdEmpty() throws IOException {
		final String ballotBoxId = "";
		final String electionEventId = null;
		DataGeneratorResponse result = ballotBoxDataGeneratorService.generate(ballotBoxId, electionEventId);
		assertFalse(result.isSuccessful());
	}

	@Test
	void generateWithIdNotFound() throws IOException {
		final String ballotBoxId = "123456";
		final String electionEventId = null;

		when(ballotBoxRepositoryMock.find(ballotBoxId)).thenReturn(JsonConstants.EMPTY_OBJECT);

		DataGeneratorResponse result = ballotBoxDataGeneratorService.generate(ballotBoxId, electionEventId);
		assertFalse(result.isSuccessful());
	}

	@Test
	void generateThrowIOException() throws IOException {
		setFieldThatSpecifiesThePathOfCertProperties();

		final String ballotBoxId = "1234aa1d3f194c11aac03e421472b6bb";
		final String electionEventId = "1234aa1d3f194c11aac03e421444b6bb";
		final String electionEventAsJson = "{ \"id\": \"1234aa1d3f194c11aac03e421472b6bb\", \"dateFrom\": \"12/12/2012\", \"dateTo\": \"14/12/2012\", \"settings\":{\"certificatesValidityPeriod\":1, \"writeInAlphabet\" : \"\"}}";
		final String ballotBoxAsJson =
				"{ \"id\": \"1234aa1d3f194c11aac03e421472b6bb\", \"defaultTitle\": \"Ballot Box Title\", \"defaultDescription\": \"Ballot Box Description\", \"alias\": \"Ballot Box Alias\", \"dateFrom\": \"12/12/2012\", \"dateTo\": \"14/12/2012\",\"gracePeriod\": \"142\","
						+ "\"electionEvent\": { \"id\": \"314bd34dcf6e4de4b771a92fa3849d3d\"},"
						+ "\"ballot\": { \"id\": \"dd5bd34dcf6e4de4b771a92fa38abc11\"},"
						+ "\"electoralAuthority\": { \"id\": \"hhhbd34dcf6e4de4b771a92fa38abhhh\"}, \"test\": \"false\"}";

		when(electionEventRepository.find(electionEventId)).thenReturn(electionEventAsJson);
		when(ballotBoxRepositoryMock.find(ballotBoxId)).thenReturn(ballotBoxAsJson);
		when(pathResolverMock.resolve(anyString())).thenReturn(pathMock);
		when(pathMock.resolve(anyString())).thenReturn(configPathMock);
		when(configPathMock.toString()).thenReturn("");

		doThrow(IOException.class).when(systemTenantPublicKeyLoaderMock).load(any(), any(), any());

		assertThrows(IOException.class, () -> ballotBoxDataGeneratorService.generate(ballotBoxId, electionEventId));
	}

	@Test
	void generateWithValidId() throws IOException {
		final String ballotBoxId = "1234aa1d3f194c11aac03e421472b6bb";
		final String electionEventId = "1234aa1d3f194c11aac03e421444b6bb";

		DataGeneratorResponse response = new DataGeneratorResponse();
		doReturn(response).when(ballotBoxDataGeneratorService).generate(ballotBoxId, electionEventId);

		DataGeneratorResponse result = ballotBoxDataGeneratorService.generate(ballotBoxId, electionEventId);
		assertTrue(result.isSuccessful());
	}

	@Test
	void generateCorrectOutputFromInputParametersWhenCreatingBallotBoxes() {
		// given
		BallotBoxParametersHolder inputParameters = getCreateBallotBoxesInputParameters();
		Path fullBallotBoxPath = temporaryFolder.resolve("genBallot.txt");

		BallotBoxesServiceOutput mockOutput = mock(BallotBoxesServiceOutput.class);
		when(mockOutput.getOutputPath()).thenReturn(fullBallotBoxPath.toString());
		when(ballotBoxGeneratorMock.generate(any())).thenReturn(mockOutput);

		final BallotBoxesServiceOutput output = ballotBoxDataGeneratorService.createBallotBoxes(inputParameters);

		assertEquals(output.getOutputPath(), fullBallotBoxPath.toString());
	}

	private BallotBoxParametersHolder getCreateBallotBoxesInputParameters() {

		Path outputFolder = temporaryFolder;

		return new BallotBoxParametersHolder("", "", "", "", outputFolder, "", null, null, null, null, null);
	}

	private void setFieldThatSpecifiesThePathOfCertProperties() throws UnsupportedEncodingException {

		ClassLoader classLoader = getClass().getClassLoader();
		String pathAsString = URLDecoder
				.decode(classLoader.getResource("certificateProperties/ballotBoxX509Certificate.properties").getPath(), StandardCharsets.UTF_8.toString());
		ReflectionTestUtils.setField(ballotBoxDataGeneratorService, "ballotBoxCertificateProperties", pathAsString);
	}
}
