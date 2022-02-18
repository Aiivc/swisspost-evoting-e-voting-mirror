/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.securedatamanager.config.engine.commands.voters.datapacks.beans;

import ch.post.it.evoting.cryptolib.certificates.bean.CredentialProperties;
import ch.post.it.evoting.securedatamanager.config.commons.datapacks.beans.InputDataPack;

public class VerificationCardSetCredentialInputDataPack extends InputDataPack {

	private final CredentialProperties verificationCardSetProperties;

	public VerificationCardSetCredentialInputDataPack(final CredentialProperties verificationCardSetProperties) {
		super();

		this.verificationCardSetProperties = verificationCardSetProperties;
	}

	public CredentialProperties getVerificationCardSetProperties() {
		return verificationCardSetProperties;
	}
}
