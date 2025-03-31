/*
 * (c) Copyright 2025 Swiss Post Ltd.
 */
package ch.post.it.evoting.controlcomponent.protocol.tally.mixonline;

import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import ch.post.it.evoting.controlcomponent.process.ElectionEventContextService;
import ch.post.it.evoting.controlcomponent.process.EncryptedVerifiableVoteService;
import ch.post.it.evoting.controlcomponent.process.LVCCAllowListEntryService;
import ch.post.it.evoting.controlcomponent.process.SetupComponentPublicKeysService;
import ch.post.it.evoting.controlcomponent.process.voting.sendvote.PartiallyDecryptedPCCService;
import ch.post.it.evoting.evotinglibraries.domain.validations.FailedValidationException;

@ExtendWith(MockitoExtension.class)
class ExtractBallotBoxesAlgorithmTest {

	@Mock
	private ElectionEventContextService electionEventContextService;

	@Mock
	private LVCCAllowListEntryService lvccAllowListEntryService;

	@Mock
	private PartiallyDecryptedPCCService partiallyDecryptedPCCService;

	@Mock
	private EncryptedVerifiableVoteService encryptedVerifiableVoteService;

	@Mock
	private SetupComponentPublicKeysService setupComponentPublicKeysService;

	@InjectMocks
	private ExtractBallotBoxesAlgorithm extractBallotBoxesAlgorithm;

	@Test
	@DisplayName("invalid election event id throws FailedValidationException")
	void invalidElectionEventIdThrows() {
		assertThrows(FailedValidationException.class, () -> extractBallotBoxesAlgorithm.extractBallotBoxes("invalid"));
	}

}
