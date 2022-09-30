/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.securedatamanager.tally;

import static ch.post.it.evoting.cryptoprimitives.domain.validations.Validations.validateUUID;
import static com.google.common.base.Preconditions.checkArgument;
import static com.google.common.base.Preconditions.checkNotNull;

import java.util.Map;
import java.util.stream.Collectors;

import javax.json.JsonArray;
import javax.json.JsonObject;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;

import ch.post.it.evoting.cryptoprimitives.domain.validations.FailedValidationException;
import ch.post.it.evoting.domain.tally.TallyComponentVotesPayload;
import ch.post.it.evoting.domain.xmlns.evotingconfig.Configuration;
import ch.post.it.evoting.domain.xmlns.evotingdecrypt.Results;
import ch.post.it.evoting.securedatamanager.config.commons.utils.JsonUtils;
import ch.post.it.evoting.securedatamanager.services.infrastructure.JsonConstants;
import ch.post.it.evoting.securedatamanager.services.infrastructure.ballotbox.BallotBoxRepository;
import ch.post.it.evoting.securedatamanager.tally.mixoffline.TallyComponentVotesService;

@Service
@ConditionalOnProperty("role.isTally")
public class TallyComponentDecryptService {

	private static final Logger LOGGER = LoggerFactory.getLogger(TallyComponentDecryptService.class);

	private final BallotBoxRepository ballotBoxRepository;
	private final TallyComponentVotesService tallyComponentVotesService;
	private final SetupComponentConfigTallyService setupComponentConfigTallyService;
	private final TallyComponentDecryptFileRepository tallyComponentDecryptFileRepository;

	public TallyComponentDecryptService(
			final BallotBoxRepository ballotBoxRepository,
			final TallyComponentVotesService tallyComponentVotesService,
			final SetupComponentConfigTallyService setupComponentConfigTallyService,
			final TallyComponentDecryptFileRepository tallyComponentDecryptFileRepository) {
		this.ballotBoxRepository = ballotBoxRepository;
		this.tallyComponentVotesService = tallyComponentVotesService;
		this.setupComponentConfigTallyService = setupComponentConfigTallyService;
		this.tallyComponentDecryptFileRepository = tallyComponentDecryptFileRepository;
	}

	/**
	 * Generates and persists the tally component decrypt file.
	 *
	 * @param electionEventId the election event id. Must be non-null and a valid UUID.
	 * @throws NullPointerException      if the election event id is null.
	 * @throws FailedValidationException if the election event id is not a valid UUID.
	 */
	public void generate(final String electionEventId) {
		validateUUID(electionEventId);

		LOGGER.debug("Generating tally component decrypt file... [electionEventId: {}]", electionEventId);

		final Configuration configuration = setupComponentConfigTallyService.load(electionEventId);
		final Results results = ContestResultsMapper.toResults(configuration, getAuthorizationAliasToTallyComponentVotesPayloadMap(electionEventId));

		tallyComponentDecryptFileRepository.save(electionEventId, results);

		LOGGER.info("Tally component decrypt file successfully generated. [electionEventId: {}]", electionEventId);
	}

	private Map<String, TallyComponentVotesPayload> getAuthorizationAliasToTallyComponentVotesPayloadMap(final String electionEventId) {
		final JsonArray ballotBoxesJsonArray = JsonUtils.getJsonObject(ballotBoxRepository.listByElectionEvent(electionEventId))
				.getJsonArray(JsonConstants.RESULT);

		record TallyComponentVotesTuple(String authorizationAlias, TallyComponentVotesPayload payload) {
		}

		return ballotBoxesJsonArray.stream()
				.map(ballotBoxJsonValue -> {
					final JsonObject ballotBoxJsonObject = (JsonObject) ballotBoxJsonValue;
					final String ballotId = ballotBoxJsonObject.getJsonObject(JsonConstants.BALLOT).getString(JsonConstants.ID);
					final String ballotBoxId = ballotBoxJsonObject.getString(JsonConstants.ID);
					final String ballotBoxAlias = ballotBoxJsonObject.getString(JsonConstants.ALIAS);

					return new TallyComponentVotesTuple(ballotBoxAlias, tallyComponentVotesService.load(electionEventId, ballotId, ballotBoxId));
				}).collect(Collectors.toMap(TallyComponentVotesTuple::authorizationAlias, TallyComponentVotesTuple::payload));
	}

	/**
	 * Loads the tally component decrypt for the given election event id and validates its signature.
	 * <p>
	 * The result of this method is cached.
	 *
	 * @param electionEventId       the election event id. Must be non-null and a valid UUID.
	 * @param contestIdentification the contest identification. Must be non-null and non-blank.
	 * @return the tally component decrypt as {@link Results}.
	 * @throws NullPointerException      if the election event id or the contest identification is null.
	 * @throws IllegalArgumentException  if the contest identification is blank.
	 * @throws FailedValidationException if the election event id is not a valid UUID.
	 */
	@Cacheable("tallyComponentDecrypts")
	public Results load(final String electionEventId, final String contestIdentification) {
		validateUUID(electionEventId);
		checkNotNull(contestIdentification);
		checkArgument(!contestIdentification.isBlank(), "The contest identification cannot be blank.");

		return tallyComponentDecryptFileRepository.load(electionEventId, contestIdentification)
				.orElseThrow(() -> new IllegalStateException(
						String.format("Could not find the requested tally component decrypt file. [electionEventId: %s, contestIdentification: %s]",
								electionEventId, contestIdentification)));
	}

}
