/*
 * (c) Copyright 2024 Swiss Post Ltd.
 */
package ch.post.it.evoting.securedatamanager.setup.process.generateprintfile;

import static ch.post.it.evoting.evotinglibraries.domain.validations.Validations.validateUUID;
import static ch.post.it.evoting.securedatamanager.shared.Constants.SETUP_COMPONENT_EVOTING_PRINT_XML;
import static com.google.common.base.Preconditions.checkState;

import java.util.Map;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Service;

import ch.post.it.evoting.domain.configuration.VoterReturnCodes;
import ch.post.it.evoting.evotinglibraries.domain.election.PrimesMappingTable;
import ch.post.it.evoting.evotinglibraries.domain.validations.FailedValidationException;
import ch.post.it.evoting.evotinglibraries.xml.xmlns.evotingconfig.Configuration;
import ch.post.it.evoting.evotinglibraries.xml.xmlns.evotingprint.VotingCardList;
import ch.post.it.evoting.securedatamanager.setup.process.VoterInitialCodesPayloadService;
import ch.post.it.evoting.securedatamanager.setup.process.VoterInitialCodesPayloadService.VoterInitialCodesByVcs;
import ch.post.it.evoting.securedatamanager.setup.process.VoterReturnCodesPayloadService;
import ch.post.it.evoting.securedatamanager.shared.process.CantonConfigService;
import ch.post.it.evoting.securedatamanager.shared.process.ElectionEventContextPayloadService;
import ch.post.it.evoting.securedatamanager.shared.process.ElectionEventService;
import ch.post.it.evoting.securedatamanager.shared.process.PathResolver;

@Service
@ConditionalOnProperty("role.isSetup")
public class SetupComponentEvotingPrintService {

	private static final Logger LOGGER = LoggerFactory.getLogger(SetupComponentEvotingPrintService.class);

	private final CantonConfigService cantonConfigConfigService;
	private final ElectionEventContextPayloadService electionEventContextPayloadService;
	private final SetupComponentEvotingPrintFileRepository setupComponentEvotingPrintFileRepository;
	private final VoterInitialCodesPayloadService voterInitialCodesPayloadService;
	private final VoterReturnCodesPayloadService voterReturnCodesPayloadService;
	private final ElectionEventService electionEventService;
	private final PathResolver pathResolver;

	public SetupComponentEvotingPrintService(
			final CantonConfigService cantonConfigConfigService,
			final ElectionEventContextPayloadService electionEventContextPayloadService,
			final SetupComponentEvotingPrintFileRepository setupComponentEvotingPrintFileRepository,
			final VoterInitialCodesPayloadService voterInitialCodesPayloadService,
			final VoterReturnCodesPayloadService voterReturnCodesPayloadService,
			final ElectionEventService electionEventService,
			final PathResolver pathResolver) {
		this.cantonConfigConfigService = cantonConfigConfigService;
		this.electionEventContextPayloadService = electionEventContextPayloadService;
		this.setupComponentEvotingPrintFileRepository = setupComponentEvotingPrintFileRepository;
		this.voterInitialCodesPayloadService = voterInitialCodesPayloadService;
		this.voterReturnCodesPayloadService = voterReturnCodesPayloadService;
		this.electionEventService = electionEventService;
		this.pathResolver = pathResolver;
	}

	/**
	 * Generates and persists the setup component evoting print file.
	 *
	 * @param electionEventId the election event id. Must be non-null and a valid UUID.
	 * @throws NullPointerException      if the election event id is null.
	 * @throws FailedValidationException if the election event id is not a valid UUID.
	 */
	public void generatePrintFile(final String electionEventId) {
		validateUUID(electionEventId);

		LOGGER.debug("Generating setup component evoting print... [electionEventId: {}]", electionEventId);

		// Gathering all data to generate evoting print file
		final Configuration configuration = cantonConfigConfigService.load(electionEventId);

		final Map<String, VoterInitialCodesByVcs> voterInitialCodesMap = voterInitialCodesPayloadService.loadVoterInitialCodesMap(electionEventId);
		final Map<String, VoterReturnCodes> voterReturnCodesMap = voterReturnCodesPayloadService.loadVoterReturnCodesMap(electionEventId);
		checkState(voterInitialCodesMap.size() == voterReturnCodesMap.size(),
				"The voter initial codes and return codes map must have the same size. [voterInitialCodesMap: %s, voterReturnCodesMap: %s]",
				voterInitialCodesMap.size(), voterReturnCodesMap.size());

		final Map<String, PrimesMappingTable> primesMappingTableMap = electionEventContextPayloadService.loadAllPrimesMappingTables(electionEventId);

		// Map data to the voting card list
		final VotingCardList votingCardList = VotingCardListMapper.toVotingCardList(configuration, voterInitialCodesMap, voterReturnCodesMap,
				primesMappingTableMap);

		setupComponentEvotingPrintFileRepository.save(electionEventId, votingCardList);

		LOGGER.info("Setup component evoting print file successfully generated. [electionEventId: {}]", electionEventId);
	}

	public String getPrintFileName() {
		return String.format(SETUP_COMPONENT_EVOTING_PRINT_XML, electionEventService.getElectionEventAlias());
	}

	public String getPrintOutputDirectory() {
		return pathResolver.resolvePrintingOutputPath().toString();
	}
}
