/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.securedatamanager.configuration.setupvoting;

import static ch.post.it.evoting.cryptoprimitives.domain.validations.Validations.validateUUID;

import java.util.List;
import java.util.Map;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Service;

import ch.post.it.evoting.cryptoprimitives.domain.election.PrimesMappingTable;
import ch.post.it.evoting.cryptoprimitives.domain.validations.FailedValidationException;
import ch.post.it.evoting.domain.xmlns.evotingconfig.Configuration;
import ch.post.it.evoting.domain.xmlns.evotingprint.VotingCardList;
import ch.post.it.evoting.securedatamanager.configuration.PrimesMappingTableService;

@Service
@ConditionalOnProperty("role.isConfig")
public class SetupComponentEvotingPrintService {

	private static final Logger LOGGER = LoggerFactory.getLogger(SetupComponentEvotingPrintService.class);

	private final VoterPrintingDataService voterPrintingDataService;
	private final PrimesMappingTableService primesMappingTableService;
	private final SetupComponentConfigConfigService setupComponentConfigConfigService;
	private final SetupComponentEvotingPrintFileRepository setupComponentEvotingPrintFileRepository;

	public SetupComponentEvotingPrintService(
			final VoterPrintingDataService voterPrintingDataService,
			final PrimesMappingTableService primesMappingTableService,
			final SetupComponentConfigConfigService setupComponentConfigConfigService,
			final SetupComponentEvotingPrintFileRepository setupComponentEvotingPrintFileRepository) {
		this.voterPrintingDataService = voterPrintingDataService;
		this.primesMappingTableService = primesMappingTableService;
		this.setupComponentConfigConfigService = setupComponentConfigConfigService;
		this.setupComponentEvotingPrintFileRepository = setupComponentEvotingPrintFileRepository;
	}

	/**
	 * Generates and persists the setup component evoting print file.
	 *
	 * @param electionEventId the election event id. Must be non-null and a valid UUID.
	 * @throws NullPointerException      if the election event id is null.
	 * @throws FailedValidationException if the election event id is not a valid UUID.
	 */
	public void generate(final String electionEventId) {
		validateUUID(electionEventId);

		LOGGER.debug("Generating setup component evoting print... [electionEventId: {}]", electionEventId);

		final Configuration configuration = setupComponentConfigConfigService.load(electionEventId);
		final Map<String, PrimesMappingTable> primesMappingTableMap = primesMappingTableService.loadAll(electionEventId);

		final List<VoterPrintingData> printingDataLines = voterPrintingDataService.loadAll(electionEventId);

		final VotingCardList votingCardList = VotingCardListMapper.toVotingCardList(configuration, printingDataLines, primesMappingTableMap);

		setupComponentEvotingPrintFileRepository.save(electionEventId, votingCardList);

		LOGGER.info("Setup component evoting print file successfully generated. [electionEventId: {}]", electionEventId);
	}
}
