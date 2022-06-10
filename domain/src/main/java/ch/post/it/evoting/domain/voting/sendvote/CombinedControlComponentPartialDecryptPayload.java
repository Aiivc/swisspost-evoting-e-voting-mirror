/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.domain.voting.sendvote;

import static ch.post.it.evoting.cryptoprimitives.utils.Validations.allEqual;
import static com.google.common.base.Preconditions.checkArgument;
import static com.google.common.base.Preconditions.checkNotNull;

import java.util.List;
import java.util.Objects;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonPropertyOrder;

@JsonPropertyOrder({ "controlComponentPartialDecryptPayloads" })
public class CombinedControlComponentPartialDecryptPayload {

	@JsonProperty
	private List<ControlComponentPartialDecryptPayload> controlComponentPartialDecryptPayloads;

	@JsonCreator
	public CombinedControlComponentPartialDecryptPayload(
			@JsonProperty("controlComponentPartialDecryptPayloads")
			final List<ControlComponentPartialDecryptPayload> controlComponentPartialDecryptPayloads) {

		checkNotNull(controlComponentPartialDecryptPayloads);
		checkConsistency(controlComponentPartialDecryptPayloads);

		this.controlComponentPartialDecryptPayloads = controlComponentPartialDecryptPayloads;
	}

	public List<ControlComponentPartialDecryptPayload> getControlComponentPartialDecryptPayloads() {
		return controlComponentPartialDecryptPayloads;
	}

	@Override
	public boolean equals(final Object o) {
		if (this == o) {
			return true;
		}
		if (o == null || getClass() != o.getClass()) {
			return false;
		}
		final CombinedControlComponentPartialDecryptPayload that = (CombinedControlComponentPartialDecryptPayload) o;
		return controlComponentPartialDecryptPayloads.equals(that.controlComponentPartialDecryptPayloads);
	}

	@Override
	public int hashCode() {
		return Objects.hash(controlComponentPartialDecryptPayloads);
	}

	private void checkConsistency(final List<ControlComponentPartialDecryptPayload> controlComponentPartialDecryptPayloads) {
		checkArgument(controlComponentPartialDecryptPayloads.size() == 4, "There must be contributions from 4 nodes.");
		checkArgument(allEqual(controlComponentPartialDecryptPayloads.stream(), ControlComponentPartialDecryptPayload::getEncryptionGroup),
				"The contribution payloads do not have all the same group.");
		checkArgument(
				allEqual(controlComponentPartialDecryptPayloads.stream(), payload -> payload.getPartiallyDecryptedEncryptedPCC().getContextIds()),
				"The contribution payloads do not have all the same contextIds.");

		final List<Integer> nodeIds = controlComponentPartialDecryptPayloads.stream()
				.map(payload -> payload.getPartiallyDecryptedEncryptedPCC().getNodeId())
				.distinct().toList();
		checkArgument(nodeIds.size() == 4, "There must be 4 different node ids.");
	}

}
