/*
 * (c) Copyright 2026 Swiss Post Ltd.
 */
package ch.post.it.evoting.votingserver.process.voting.sendvote;

import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;

@Converter
public class EncryptedAbstentionVectorConverter implements AttributeConverter<EncryptedAbstentionVector, String> {

	@Override
	public String convertToDatabaseColumn(final EncryptedAbstentionVector encryptedAbstentionVector) {
		return encryptedAbstentionVector != null ? encryptedAbstentionVector.value() : null;
	}

	@Override
	public EncryptedAbstentionVector convertToEntityAttribute(final String value) {
		return value != null ? new EncryptedAbstentionVector(value) : null;
	}

}
