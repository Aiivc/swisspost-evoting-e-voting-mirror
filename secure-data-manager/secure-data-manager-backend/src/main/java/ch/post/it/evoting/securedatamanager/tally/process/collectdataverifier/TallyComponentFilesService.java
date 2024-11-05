/*
 * (c) Copyright 2024 Swiss Post Ltd.
 */
package ch.post.it.evoting.securedatamanager.tally.process.collectdataverifier;

import static ch.post.it.evoting.cryptoprimitives.collection.ImmutableMap.toImmutableMap;
import static ch.post.it.evoting.evotinglibraries.domain.validations.Validations.validateUUID;

import java.util.function.Predicate;

import jakarta.json.JsonArray;
import jakarta.json.JsonObject;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Service;

import com.google.common.collect.MoreCollectors;

import ch.post.it.evoting.cryptoprimitives.collection.ImmutableList;
import ch.post.it.evoting.cryptoprimitives.collection.ImmutableMap;
import ch.post.it.evoting.domain.tally.BallotBoxStatus;
import ch.post.it.evoting.evotinglibraries.domain.tally.TallyComponentVotesPayload;
import ch.post.it.evoting.evotinglibraries.domain.validations.FailedValidationException;
import ch.post.it.evoting.evotinglibraries.xml.xmlns.evotingconfig.AuthorizationType;
import ch.post.it.evoting.evotinglibraries.xml.xmlns.evotingconfig.Configuration;
import ch.post.it.evoting.securedatamanager.shared.JsonConstants;
import ch.post.it.evoting.securedatamanager.shared.process.BallotBoxRepository;
import ch.post.it.evoting.securedatamanager.shared.process.EvotingConfigService;
import ch.post.it.evoting.securedatamanager.shared.process.JsonUtils;
import ch.post.it.evoting.securedatamanager.tally.process.TallyComponentVotesService;

@Service
@ConditionalOnProperty("role.isTally")
public class TallyComponentFilesService {

	private static final Logger LOGGER = LoggerFactory.getLogger(TallyComponentFilesService.class);

	private final TallyComponentEch0222Service tallyComponentEch0222Service;
	private final EvotingConfigService evotingConfigService;
	private final BallotBoxRepository ballotBoxRepository;
	private final TallyComponentVotesService tallyComponentVotesService;

	public TallyComponentFilesService(
			final TallyComponentEch0222Service tallyComponentEch0222Service,
			final EvotingConfigService evotingConfigService,
			final BallotBoxRepository ballotBoxRepository,
			final TallyComponentVotesService tallyComponentVotesService) {
		this.tallyComponentEch0222Service = tallyComponentEch0222Service;
		this.evotingConfigService = evotingConfigService;
		this.ballotBoxRepository = ballotBoxRepository;
		this.tallyComponentVotesService = tallyComponentVotesService;
	}

	/**
	 * Generates and persists the tally output files.
	 *
	 * @param electionEventId the election event id. Must be non-null and a valid UUID.
	 * @throws NullPointerException      if the election event id is null.
	 * @throws FailedValidationException if the election event id is not a valid UUID.
	 */
	public void generate(final String electionEventId) {
		validateUUID(electionEventId);

		LOGGER.debug("Generating tally files... [electionEventId: {}]", electionEventId);

		final ImmutableMap<String, TallyComponentVotesPayload> authorizationNameToTallyComponentVotesPayloadMap =
				getAuthorizationNameToTallyComponentVotesPayloadMap(electionEventId);

		tallyComponentEch0222Service.generate(electionEventId, authorizationNameToTallyComponentVotesPayloadMap);

		LOGGER.info("Tally files successfully generated. [electionEventId: {}]", electionEventId);
	}

	/**
	 * @return the map of configuration authorizations to corresponding tally component votes payload for all ballot boxes that are decrypted and
	 * synchronized. The mapping is done through the field {@link AuthorizationType#getAuthorizationName()}.
	 */
	private ImmutableMap<String, TallyComponentVotesPayload> getAuthorizationNameToTallyComponentVotesPayloadMap(final String electionEventId) {

		final Configuration configuration = evotingConfigService.load();
		final ImmutableList<AuthorizationType> allAuthorizations = ImmutableList.from(configuration.getAuthorizations().getAuthorization());

		final JsonArray ballotBoxesJsonArray = JsonUtils.getJsonObject(ballotBoxRepository.listByElectionEvent(electionEventId))
				.getJsonArray(JsonConstants.RESULT);

		final Predicate<JsonObject> isDecrypted = bb -> BallotBoxStatus.DECRYPTED.name().equals(bb.getString(JsonConstants.STATUS));

		record TallyComponentVotesTuple(String authorizationName, TallyComponentVotesPayload tallyComponentVotesPayload) {
		}

		// Ballot box default title corresponds to the authorization name.

		return ballotBoxesJsonArray.stream()
				.parallel()
				.map(JsonObject.class::cast)
				.filter(isDecrypted)
				.map(ballotBoxJsonObject -> {
					final String ballotBoxId = ballotBoxJsonObject.getString(JsonConstants.ID);

					// Ballot box default title corresponds to the authorization name.
					final String ballotBoxDefaultTitle = ballotBoxJsonObject.getString(JsonConstants.DEFAULT_TITLE);

					final String authorizationName = allAuthorizations.stream().parallel()
							.map(AuthorizationType::getAuthorizationName)
							.filter(name -> name.equals(ballotBoxDefaultTitle))
							.collect(MoreCollectors.onlyElement());

					return new TallyComponentVotesTuple(authorizationName, tallyComponentVotesService.load(electionEventId, ballotBoxId));
				})
				.collect(toImmutableMap(TallyComponentVotesTuple::authorizationName, TallyComponentVotesTuple::tallyComponentVotesPayload));
	}

}
