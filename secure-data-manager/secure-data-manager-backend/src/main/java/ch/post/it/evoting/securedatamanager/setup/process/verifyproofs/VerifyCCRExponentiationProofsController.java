/*
 * (c) Copyright 2026 Swiss Post Ltd.
 */
package ch.post.it.evoting.securedatamanager.setup.process.verifyproofs;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import ch.post.it.evoting.securedatamanager.shared.process.ElectionEventService;

@RestController
@RequestMapping("/sdm-setup/verify-ccr-exponentiation-proofs")
@ConditionalOnProperty("role.isSetup")
public class VerifyCCRExponentiationProofsController {

	private static final Logger LOGGER = LoggerFactory.getLogger(VerifyCCRExponentiationProofsController.class);

	private final ElectionEventService electionEventService;
	private final VerifyCCRExponentiationProofsProcessService verifyCCRExponentiationProofsProcessService;

	public VerifyCCRExponentiationProofsController(
			final ElectionEventService electionEventService,
			final VerifyCCRExponentiationProofsProcessService verifyCCRExponentiationProofsProcessService) {
		this.electionEventService = electionEventService;
		this.verifyCCRExponentiationProofsProcessService = verifyCCRExponentiationProofsProcessService;
	}

	@PostMapping
	public void verify() {
		LOGGER.debug("Starting verification of CCR exponentiation proofs...");

		final String electionEventId = electionEventService.findElectionEventId();
		verifyCCRExponentiationProofsProcessService.verify(electionEventId);

		LOGGER.info("The verification of CCR exponentiation proofs has been started. [electionEventId: {}]", electionEventId);
	}

}
