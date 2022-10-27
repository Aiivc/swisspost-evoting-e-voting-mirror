/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.securedatamanager.tally;

import static ch.post.it.evoting.cryptoprimitives.domain.validations.Validations.validateUUID;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Service;

import ch.post.it.evoting.cryptoprimitives.domain.validations.FailedValidationException;

@Service
@ConditionalOnProperty("role.isTally")
public class TallyComponentFilesService {

	private static final Logger LOGGER = LoggerFactory.getLogger(TallyComponentFilesService.class);

	private final TallyComponentDecryptService tallyComponentDecryptService;
	private final TallyComponentEch0110Service tallyComponentEch0110Service;
	private final TallyComponentEch0222Service tallyComponentEch0222Service;

	public TallyComponentFilesService(
			final TallyComponentDecryptService tallyComponentDecryptService,
			final TallyComponentEch0110Service tallyComponentEch0110Service,
			final TallyComponentEch0222Service tallyComponentEch0222Service) {
		this.tallyComponentDecryptService = tallyComponentDecryptService;
		this.tallyComponentEch0110Service = tallyComponentEch0110Service;
		this.tallyComponentEch0222Service = tallyComponentEch0222Service;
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

		tallyComponentDecryptService.generate(electionEventId);
		tallyComponentEch0110Service.generate(electionEventId);
		tallyComponentEch0222Service.generate(electionEventId);

		LOGGER.info("Tally files successfully generated. [electionEventId: {}]", electionEventId);
	}

}
