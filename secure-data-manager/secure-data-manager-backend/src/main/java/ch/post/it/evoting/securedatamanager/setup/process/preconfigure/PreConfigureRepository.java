/*
 * (c) Copyright 2025 Swiss Post Ltd.
 */
package ch.post.it.evoting.securedatamanager.setup.process.preconfigure;

import static ch.post.it.evoting.cryptoprimitives.collection.ImmutableList.toImmutableList;
import static com.google.common.base.Preconditions.checkState;

import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.format.DateTimeFormatter;
import java.util.Optional;

import jakarta.json.Json;
import jakarta.json.JsonArray;
import jakarta.json.JsonArrayBuilder;
import jakarta.json.JsonObject;
import jakarta.json.JsonObjectBuilder;
import jakarta.json.JsonString;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Repository;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.ObjectReader;
import com.fasterxml.jackson.databind.node.ObjectNode;
import com.orientechnologies.orient.core.storage.ORecordDuplicatedException;

import ch.post.it.evoting.cryptoprimitives.collection.ImmutableList;
import ch.post.it.evoting.domain.tally.BallotBoxStatus;
import ch.post.it.evoting.evotinglibraries.domain.LocalDateTimeUtils;
import ch.post.it.evoting.evotinglibraries.xml.xmlns.evotingconfig.Configuration;
import ch.post.it.evoting.securedatamanager.setup.process.SetupEvotingConfigFileRepository;
import ch.post.it.evoting.securedatamanager.shared.Constants;
import ch.post.it.evoting.securedatamanager.shared.JsonConstants;
import ch.post.it.evoting.securedatamanager.shared.process.BallotBoxRepository;
import ch.post.it.evoting.securedatamanager.shared.process.ElectionEventRepository;
import ch.post.it.evoting.securedatamanager.shared.process.ElectoralBoardRepository;
import ch.post.it.evoting.securedatamanager.shared.process.EntityRepository;
import ch.post.it.evoting.securedatamanager.shared.process.EvotingConfigFileRepository;
import ch.post.it.evoting.securedatamanager.shared.process.JsonUtils;
import ch.post.it.evoting.securedatamanager.shared.process.PathResolver;
import ch.post.it.evoting.securedatamanager.shared.process.Status;
import ch.post.it.evoting.securedatamanager.shared.process.VerificationCardSetRepository;

/**
 * Saves the election configuration information to the corresponding repositories.
 */
@Repository
@ConditionalOnProperty("role.isSetup")
public class PreConfigureRepository {

	private static final Logger LOGGER = LoggerFactory.getLogger(PreConfigureRepository.class);

	private static final String ERROR_SAVING_DUPLICATED = "Error saving entity: {}. It is duplicated.";

	private final ElectionEventRepository electionEventRepository;
	private final BallotBoxRepository ballotBoxRepository;
	private final VerificationCardSetRepository verificationCardSetRepository;
	private final ElectoralBoardRepository electoralBoardRepository;
	private final ObjectReader jsonReader;
	private final EvotingConfigFileRepository evotingConfigFileRepository;
	private final ObjectMapper objectMapper;
	private final PathResolver pathResolver;

	public PreConfigureRepository(
			final ElectionEventRepository electionEventRepository,
			final BallotBoxRepository ballotBoxRepository,
			final VerificationCardSetRepository verificationCardSetRepository,
			final ElectoralBoardRepository electoralBoardRepository,
			final ObjectReader jsonReader,
			final SetupEvotingConfigFileRepository setupEvotingConfigFileRepository,
			final ObjectMapper objectMapper,
			final PathResolver pathResolver) {
		this.electionEventRepository = electionEventRepository;
		this.ballotBoxRepository = ballotBoxRepository;
		this.verificationCardSetRepository = verificationCardSetRepository;
		this.electoralBoardRepository = electoralBoardRepository;
		this.jsonReader = jsonReader;
		this.evotingConfigFileRepository = setupEvotingConfigFileRepository;
		this.objectMapper = objectMapper;
		this.pathResolver = pathResolver;
	}

	/**
	 * Creates the elections_config using the configuration-anonymized and saves it. Saves the input files: configuration-anonymized and
	 * encryptionParameters.
	 *
	 * @return the generated election event id.
	 */
	public String createElectionsConfig() throws IOException {
		LOGGER.debug("Creating the elections_config...");

		// Get input file (configuration-anonymized.xml)
		final Configuration configuration = evotingConfigFileRepository.load()
				.orElseThrow(() -> new IllegalArgumentException(
						"A configuration-anonymized.xml file is needed for the election event pre-configuration."));
		checkState(configuration.getHeader().getVoterTotal() == configuration.getRegister().getVoter().size(),
				"The counted number of voters in the configuration-anonymized does not equal the voter total.");

		// Create and save elections_config
		final ObjectNode electionsConfig = ElectionsConfigFactory.createElectionsConfig(configuration);
		final Path electionsConfigPath = pathResolver.resolveConfigurationPath().resolve(Constants.SDM_CONFIG_FILE_NAME_ELECTIONS_CONFIG);
		try {
			final byte[] electionsConfigBytes = objectMapper.writeValueAsBytes(electionsConfig);
			Files.write(electionsConfigPath, electionsConfigBytes);
			LOGGER.info("Successfully persisted the elections_config. [path: {}]", electionsConfigPath);
		} catch (final IOException e) {
			throw new UncheckedIOException("Failed to serialize elections_config.", e);
		}

		final String electionEventId = electionsConfig.get(JsonConstants.ELECTION_EVENTS).get(0).get(JsonConstants.ID).asText();

		LOGGER.info("Election pre-configuration completed.");

		return electionEventId;
	}

	/**
	 * Loads the election event in the database based on the election_config json.
	 *
	 * @throws IOException if there are any problem during json parsing.
	 */
	public void loadElectionEventInDatabase() throws IOException {
		// result
		final JsonObjectBuilder jsonBuilderResult = Json.createObjectBuilder();

		// load json from file
		final Path electionsConfigPath = pathResolver.resolveConfigurationPath().resolve(Constants.SDM_CONFIG_FILE_NAME_ELECTIONS_CONFIG);
		try (final InputStream is = Files.newInputStream(electionsConfigPath)) {

			final JsonNode rootNode = jsonReader.readTree(is);

			// save election events
			final JsonNode enrichedElectionEvents = enrichElectionEvents(rootNode);
			saveElectionEvents(jsonBuilderResult, enrichedElectionEvents);

			// save ballot boxes
			saveBallotBoxes(jsonBuilderResult, rootNode);

			// save verification card sets
			saveVerificationCardSets(jsonBuilderResult, rootNode);

			// save electoral boards
			saveElectoralBoards(jsonBuilderResult, rootNode);

			// because the relations electoralboard/ballotbox we needed to put them in the json
			final JsonObject result = jsonBuilderResult.build();
			final JsonArray arrayVerificationCardSets = result.getJsonArray(JsonConstants.VERIFICATION_CARD_SETS);
			if (!arrayVerificationCardSets.isEmpty()) {
				updateVerificationCardSets(ImmutableList.from(arrayVerificationCardSets.getValuesAs(JsonString.class)));
			}
			final JsonArray arrayElectoralBoards = result.getJsonArray(JsonConstants.ELECTORAL_BOARDS);
			if (!arrayElectoralBoards.isEmpty()) {
				updateElectoralBoards(ImmutableList.from(arrayElectoralBoards.getValuesAs(JsonString.class)));
			}
		}
	}

	// save electoral boards
	private void saveElectoralBoards(final JsonObjectBuilder jsonBuilderResult, final JsonNode rootNode) {
		final JsonArrayBuilder jsonArraySaved = saveFromTree(rootNode.path(JsonConstants.ELECTORAL_BOARDS), electoralBoardRepository,
				Status.class);
		jsonBuilderResult.add(JsonConstants.ELECTORAL_BOARDS, jsonArraySaved);
	}

	// save verification card sets
	private void saveVerificationCardSets(final JsonObjectBuilder jsonBuilderResult, final JsonNode rootNode) {
		final JsonArrayBuilder jsonArraySaved = saveFromTree(rootNode.path(JsonConstants.VERIFICATION_CARD_SETS), verificationCardSetRepository,
				Status.class);
		jsonBuilderResult.add(JsonConstants.VERIFICATION_CARD_SETS, jsonArraySaved);
	}

	// save ballot boxes
	private void saveBallotBoxes(final JsonObjectBuilder jsonBuilderResult, final JsonNode rootNode) {
		final JsonArrayBuilder jsonArraySaved = saveFromTree(rootNode.path(JsonConstants.BALLOT_BOXES), ballotBoxRepository, BallotBoxStatus.class);
		jsonBuilderResult.add(JsonConstants.BALLOT_BOXES, jsonArraySaved);
	}

	// save election events
	private void saveElectionEvents(final JsonObjectBuilder jsonBuilderResult, final JsonNode rootNode) {
		final JsonArrayBuilder jsonArraySaved = saveFromTree(rootNode.path(JsonConstants.ELECTION_EVENTS), electionEventRepository, Status.class);
		jsonBuilderResult.add(JsonConstants.ELECTION_EVENTS, jsonArraySaved);

	}

	// save election events
	private JsonNode enrichElectionEvents(final JsonNode rootNode) throws IOException {
		final JsonArrayBuilder jsonArrayProcessed = Json.createArrayBuilder();
		for (final JsonNode electionEventNode : rootNode.path(JsonConstants.ELECTION_EVENTS)) {

			final String electionEventId = electionEventNode.get(JsonConstants.ID).textValue();
			((ObjectNode) electionEventNode).put(JsonConstants.STATUS, Status.LOCKED.name());

			for (final JsonNode settingNode : rootNode.path(JsonConstants.SETTINGS)) {
				// add settings and status
				if (electionEventId.equals(settingNode.get(JsonConstants.ELECTION_EVENT).get(JsonConstants.ID).asText())) {
					final JsonObject electionEvent = JsonUtils.getJsonObject(electionEventNode.toString());
					final JsonObject setting = JsonUtils.getJsonObject(settingNode.toString());
					final JsonObject electionEventWithSettings = JsonUtils.jsonObjectToBuilder(electionEvent).add(JsonConstants.SETTINGS, setting)
							.build();
					jsonArrayProcessed.add(electionEventWithSettings);
				}
			}
		}

		final String json = Json.createObjectBuilder().add(JsonConstants.ELECTION_EVENTS, jsonArrayProcessed).build().toString();

		return jsonReader.readTree(json);
	}

	// Save from a set of entities taking into account status
	private <E extends Enum<E>> JsonArrayBuilder saveFromTree(final JsonNode path, final EntityRepository repository, final Class<E> enumClazz) {
		final JsonArrayBuilder jsonArraySaved = Json.createArrayBuilder();
		for (final JsonNode node : path) {
			try {
				// add status attribute to the object with the current status as value
				final String json = node.toString();
				final JsonObject object = JsonUtils.getJsonObject(json);
				final JsonObject jsonObjectWithStatus = JsonUtils.jsonObjectToBuilder(object)
						.add(JsonConstants.DETAILS, LocalDateTimeUtils.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ss")))
						.add(JsonConstants.SYNCHRONIZED, Boolean.TRUE.toString()).build();
				final Optional<String> optionalId = saveOrUpdate(jsonObjectWithStatus, repository, enumClazz);
				optionalId.ifPresent(jsonArraySaved::add);
			} catch (final ORecordDuplicatedException e) {
				// duplicated error
				final String entityName = repository.getClass().getName();
				LOGGER.error(ERROR_SAVING_DUPLICATED, entityName, e);
			}
		}
		return jsonArraySaved;
	}

	private <E extends Enum<E>> Optional<String> saveOrUpdate(final JsonObject entityObject, final EntityRepository repository,
			final Class<E> enumClazz) {
		final String id = entityObject.getString(JsonConstants.ID);
		final String foundEntityString = repository.find(id);
		final JsonObject foundEntityObject = JsonUtils.getJsonObject(foundEntityString);
		Optional<String> resultId = Optional.empty();
		if (foundEntityObject.isEmpty()) {
			repository.save(entityObject.toString());
			resultId = Optional.of(id);
		} else if (!foundEntityObject.containsKey(JsonConstants.STATUS) || !entityObject.containsKey(JsonConstants.STATUS)) {
			repository.update(entityObject.toString());
			resultId = Optional.of(id);
		} else {

			try {

				final String entityStatus = entityObject.getString(JsonConstants.STATUS);
				final E entityStatusEnumValue = Enum.valueOf(enumClazz, entityStatus);
				final String foundEntityStatus = foundEntityObject.getString(JsonConstants.STATUS);
				final E foundEntityStatusEnumValue = Enum.valueOf(enumClazz, foundEntityStatus);

				if (foundEntityStatusEnumValue.compareTo(entityStatusEnumValue) < 0) {
					repository.delete(id);
					repository.save(entityObject.toString());
					resultId = Optional.of(id);
				} else {
					// Entity status is before or equal to current status.
					LOGGER.debug(
							"Entity status is before or equal to current status, must not be updated. Entity {}, Entity status {}, Current status {}",
							id, entityStatusEnumValue, foundEntityStatusEnumValue);
				}
			} catch (final IllegalArgumentException e) {
				LOGGER.error("Not supported entity status found. You might need a new version of this tool that supports such type.", e);
			}
		}
		return resultId;
	}

	private void updateVerificationCardSets(final ImmutableList<JsonString> ids) {
		final ImmutableList<String> list = ids.stream().map(JsonString::getString).collect(toImmutableList());
		verificationCardSetRepository.updateRelatedBallotBox(list);
	}

	private void updateElectoralBoards(final ImmutableList<JsonString> ids) {
		final ImmutableList<String> list = ids.stream().map(JsonString::getString).collect(toImmutableList());
		electoralBoardRepository.updateRelatedBallotBox(list);
	}

}
