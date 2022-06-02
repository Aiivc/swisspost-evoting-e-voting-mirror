/*
 * (c) Copyright 2022 Swiss Post Ltd
 */
package ch.post.it.evoting.securedatamanager.batch.batch;

import static ch.post.it.evoting.cryptoprimitives.domain.validations.UUIDValidations.validateUUID;
import static org.msgpack.core.Preconditions.checkArgument;

import java.security.SignatureException;
import java.util.ArrayList;
import java.util.List;

import org.springframework.batch.core.configuration.annotation.JobScope;
import org.springframework.batch.item.ItemProcessor;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;

import ch.post.it.evoting.cryptoprimitives.domain.returncodes.ChoiceCodeGenerationDTO;
import ch.post.it.evoting.cryptoprimitives.domain.returncodes.ReturnCodeGenerationResponsePayload;
import ch.post.it.evoting.cryptoprimitives.domain.signature.Alias;
import ch.post.it.evoting.cryptoprimitives.hashing.Hashable;
import ch.post.it.evoting.cryptoprimitives.signing.SignatureKeystoreService;
import ch.post.it.evoting.domain.ChannelSecurityContextData;
import ch.post.it.evoting.domain.InvalidPayloadSignatureException;
import ch.post.it.evoting.securedatamanager.commons.domain.VerificationCardIdValues;

/**
 * The nodeContributions refers to the contributions of the control components generated in GenEncLongCodeShares.
 */
@Service
@JobScope
public class NodeContributionsProcessor implements ItemProcessor<NodeContributions, List<VerificationCardIdValues>> {

	private final SignatureKeystoreService<Alias> signatureKeystoreService;

	public NodeContributionsProcessor(
			@Qualifier("keystoreServiceSdmConfig")
			final SignatureKeystoreService<Alias> signatureKeystoreService) {

		this.signatureKeystoreService = signatureKeystoreService;

	}

	@Override
	public List<VerificationCardIdValues> process(final NodeContributions nodeContributions) throws Exception {
		final List<ChoiceCodeGenerationDTO<ReturnCodeGenerationResponsePayload>> nodeContributionResponse = nodeContributions.getNodeContributionResponse();

		verifySignatures(nodeContributionResponse);
		verifyIdsConsistency(nodeContributionResponse);

		return buildResponse(nodeContributionResponse);
	}

	private void verifyIdsConsistency(final List<ChoiceCodeGenerationDTO<ReturnCodeGenerationResponsePayload>> nodeContributions) {
		checkArgument(!nodeContributions.isEmpty(), "The node contributions list can not be empty.");

		final String electionEventId = nodeContributions.get(0).getPayload().getElectionEventId();
		final String verificationCardSetId = nodeContributions.get(0).getPayload().getVerificationCardSetId();
		final int chunkId = nodeContributions.get(0).getPayload().getChunkId();

		validateUUID(electionEventId);
		validateUUID(verificationCardSetId);

		checkArgument(nodeContributions.stream().map(ChoiceCodeGenerationDTO::getPayload).map(ReturnCodeGenerationResponsePayload::getElectionEventId)
				.allMatch(eeid -> eeid.equals(electionEventId)), "All node contributions must be have the same election event id.");
		checkArgument(
				nodeContributions.stream().map(ChoiceCodeGenerationDTO::getPayload).map(ReturnCodeGenerationResponsePayload::getVerificationCardSetId)
						.allMatch(vcsid -> vcsid.equals(verificationCardSetId)),
				"All node contributions must be have the same verification card set id.");
		checkArgument(nodeContributions.stream().map(ChoiceCodeGenerationDTO::getPayload).map(ReturnCodeGenerationResponsePayload::getChunkId)
				.allMatch(cid -> cid.equals(chunkId)), "All node contributions must be have the same chunk id.");
	}

	private void verifySignatures(final List<ChoiceCodeGenerationDTO<ReturnCodeGenerationResponsePayload>> nodeContributions) {

		for (final ChoiceCodeGenerationDTO<ReturnCodeGenerationResponsePayload> returnCodeNoteContribution : nodeContributions) {
			final ReturnCodeGenerationResponsePayload responsePayload = returnCodeNoteContribution.getPayload();

			final Hashable additionalContextData = ChannelSecurityContextData.encryptedCodeShares(responsePayload.getNodeId(),
					responsePayload.getElectionEventId(), responsePayload.getVerificationCardSetId());

			final byte[] signature = responsePayload.getSignature().getSignatureContents();

			final boolean isSignatureValid;
			try {
				isSignatureValid = signatureKeystoreService.verifySignature(
						Alias.getControlComponentByNodeId(responsePayload.getNodeId()), responsePayload, additionalContextData,
						signature);
			} catch (SignatureException e) {
				throw new IllegalStateException(
						String.format("Unable to verify signature [nodeId %s, electionEventId: %s, verificationCardSetId: %s]",
								responsePayload.getNodeId(), responsePayload.getElectionEventId(), responsePayload.getVerificationCardSetId()), e);
			}

			if (!isSignatureValid) {
				throw new InvalidPayloadSignatureException(ReturnCodeGenerationResponsePayload.class,
						String.format("[nodeId %s, electionEventId: %s, verificationCardSetId: %s]",
								responsePayload.getNodeId(), responsePayload.getElectionEventId(), responsePayload.getVerificationCardSetId()));
			}
		}
	}

	private List<VerificationCardIdValues> buildResponse(
			final List<ChoiceCodeGenerationDTO<ReturnCodeGenerationResponsePayload>> nodeContributionResponse) {

		final List<VerificationCardIdValues> response = new ArrayList<>();

		final int chunkSize = nodeContributionResponse.get(0).getPayload().getReturnCodeGenerationOutputs().size();
		for (int i = 0; i < chunkSize; i++) {
			// The verification card id is the same for all nodes.
			final String verificationCardId = nodeContributionResponse.get(0).getPayload().getReturnCodeGenerationOutputs().get(i)
					.getVerificationCardId();

			response.add(new VerificationCardIdValues(verificationCardId));
		}

		return response;
	}
}
