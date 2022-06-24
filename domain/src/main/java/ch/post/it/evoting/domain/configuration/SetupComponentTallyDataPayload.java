/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */

package ch.post.it.evoting.domain.configuration;

import static ch.post.it.evoting.cryptoprimitives.domain.validations.Validations.validateUUID;
import static ch.post.it.evoting.cryptoprimitives.utils.Validations.allEqual;
import static com.google.common.base.Preconditions.checkArgument;
import static com.google.common.base.Preconditions.checkNotNull;

import java.util.HashSet;
import java.util.List;
import java.util.Objects;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonPropertyOrder;
import com.fasterxml.jackson.databind.annotation.JsonDeserialize;

import ch.post.it.evoting.cryptoprimitives.domain.returncodes.SignedPayload;
import ch.post.it.evoting.cryptoprimitives.domain.signature.CryptoPrimitivesSignature;
import ch.post.it.evoting.cryptoprimitives.domain.validations.Validations;
import ch.post.it.evoting.cryptoprimitives.elgamal.ElGamalMultiRecipientPublicKey;
import ch.post.it.evoting.cryptoprimitives.hashing.Hashable;
import ch.post.it.evoting.cryptoprimitives.hashing.HashableList;
import ch.post.it.evoting.cryptoprimitives.hashing.HashableString;
import ch.post.it.evoting.cryptoprimitives.math.GqGroup;
import ch.post.it.evoting.cryptoprimitives.math.GroupVector;

@JsonDeserialize(using = SetupComponentTallyDataPayloadDeserializer.class)
@JsonPropertyOrder({ "electionEventId", "verificationCardSetId", "encryptionGroup", "verificationCardIds", "verificationCardPublicKeys",
		"primesMappingTable", "signature" })
public class SetupComponentTallyDataPayload implements SignedPayload {

	@JsonProperty
	private final String electionEventId;

	@JsonProperty
	private final String verificationCardSetId;

	@JsonProperty
	private final GqGroup encryptionGroup;

	@JsonProperty
	private final List<String> verificationCardIds;

	@JsonProperty
	private final GroupVector<ElGamalMultiRecipientPublicKey, GqGroup> verificationCardPublicKeys;

	@JsonProperty
	private final PrimesMappingTable primesMappingTable;

	@JsonProperty
	private CryptoPrimitivesSignature signature;

	@JsonCreator
	public SetupComponentTallyDataPayload(
			@JsonProperty("electionEventId")
			final String electionEventId,

			@JsonProperty("verificationCardSetId")
			final String verificationCardSetId,

			@JsonProperty("encryptionGroup")
			final GqGroup encryptionGroup,

			@JsonProperty("verificationCardIds")
			final List<String> verificationCardIds,

			@JsonProperty("verificationCardPublicKeys")
			final GroupVector<ElGamalMultiRecipientPublicKey, GqGroup> verificationCardPublicKeys,

			@JsonProperty("primesMappingTable")
			final PrimesMappingTable primesMappingTable,

			@JsonProperty("signature")
			final CryptoPrimitivesSignature signature) {

		this(electionEventId, verificationCardSetId, encryptionGroup, verificationCardIds, verificationCardPublicKeys, primesMappingTable);
		this.signature = checkNotNull(signature);
	}

	public SetupComponentTallyDataPayload(
			final String electionEventId,
			final String verificationCardSetId,
			final GqGroup encryptionGroup,
			final List<String> verificationCardIds,
			final GroupVector<ElGamalMultiRecipientPublicKey, GqGroup> verificationCardPublicKeys,
			final PrimesMappingTable primesMappingTable) {
		this.electionEventId = validateUUID(electionEventId);
		this.verificationCardSetId = validateUUID(verificationCardSetId);
		this.encryptionGroup = checkNotNull(encryptionGroup);

		this.verificationCardIds = List.copyOf(checkNotNull(verificationCardIds));
		checkArgument(!this.verificationCardIds.isEmpty(), "The verification card ids list must be non-empty.");
		this.verificationCardIds.forEach(Validations::validateUUID);
		checkArgument(new HashSet<>(this.verificationCardIds).size() == verificationCardIds.size(),
				"The verification card ids list must not contain any duplicated id.");

		this.verificationCardPublicKeys = checkNotNull(verificationCardPublicKeys);
		checkArgument(!this.verificationCardPublicKeys.isEmpty(), "The verification card public keys list must be non-empty.");
		checkArgument(allEqual(verificationCardPublicKeys.stream(), ElGamalMultiRecipientPublicKey::getGroup),
				"All verification card public keys should have the same group.");
		checkArgument(this.verificationCardPublicKeys.get(0).getGroup().equals(this.encryptionGroup),
				"The encryption group must be the same as the group of the verification card public keys");

		checkArgument(this.verificationCardIds.size() == this.verificationCardPublicKeys.size(),
				"The verification card ids list size must be equal to the verification card public keys list size.");

		this.primesMappingTable = checkNotNull(primesMappingTable);
		checkArgument(this.encryptionGroup.equals(this.primesMappingTable.getPTable().getGroup()),
				"The encryption group must be the same as the primes mapping table.");
	}

	public String getElectionEventId() {
		return electionEventId;
	}

	public String getVerificationCardSetId() {
		return verificationCardSetId;
	}

	public GqGroup getEncryptionGroup() {
		return encryptionGroup;
	}

	public List<String> getVerificationCardIds() {
		return List.copyOf(verificationCardIds);
	}

	public GroupVector<ElGamalMultiRecipientPublicKey, GqGroup> getVerificationCardPublicKeys() {
		return verificationCardPublicKeys;
	}

	public PrimesMappingTable getPrimesMappingTable() {
		return primesMappingTable;
	}

	@Override
	public CryptoPrimitivesSignature getSignature() {
		return signature;
	}

	@Override
	public void setSignature(final CryptoPrimitivesSignature signature) {
		this.signature = checkNotNull(signature);
	}

	@Override
	public List<Hashable> toHashableForm() {
		return List.of(
				HashableString.from(electionEventId),
				HashableString.from(verificationCardSetId),
				encryptionGroup,
				HashableList.from(verificationCardIds.stream().map(HashableString::from).toList()),
				verificationCardPublicKeys,
				primesMappingTable);
	}

	@Override
	public boolean equals(final Object o) {
		if (this == o) {
			return true;
		}
		if (o == null || getClass() != o.getClass()) {
			return false;
		}

		final SetupComponentTallyDataPayload that = (SetupComponentTallyDataPayload) o;
		return electionEventId.equals(that.electionEventId) &&
				verificationCardSetId.equals(that.verificationCardSetId) &&
				encryptionGroup.equals(that.encryptionGroup) &&
				verificationCardIds.equals(that.verificationCardIds) &&
				verificationCardPublicKeys.equals(that.verificationCardPublicKeys) &&
				primesMappingTable.equals(that.primesMappingTable) &&
				Objects.equals(signature, that.signature);
	}

	@Override
	public int hashCode() {
		return Objects.hash(
				electionEventId,
				verificationCardSetId,
				encryptionGroup,
				verificationCardIds,
				verificationCardPublicKeys,
				primesMappingTable,
				signature);
	}
}
