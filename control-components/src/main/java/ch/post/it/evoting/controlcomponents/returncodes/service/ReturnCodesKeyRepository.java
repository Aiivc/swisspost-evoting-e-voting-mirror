/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.controlcomponents.returncodes.service;

import java.security.KeyManagementException;
import java.security.cert.X509Certificate;

import org.springframework.stereotype.Service;

import ch.post.it.evoting.controlcomponents.keymanagement.KeysManager;
import ch.post.it.evoting.cryptolib.elgamal.bean.ElGamalPrivateKey;
import ch.post.it.evoting.cryptolib.elgamal.bean.ElGamalPublicKey;
import ch.post.it.evoting.cryptolib.mathematical.groups.impl.ZpSubgroup;

@Service
public class ReturnCodesKeyRepository {

	private final KeysManager keysManager;

	public ReturnCodesKeyRepository(final KeysManager keysManager) {
		this.keysManager = keysManager;
	}

	public ElGamalPrivateKey getCcrjReturnCodesGenerationSecretKey(final String electionEventId, final String verificationCardSetId)
			throws KeyManagementException {
		return keysManager.getCcrjReturnCodesGenerationSecretKey(electionEventId, verificationCardSetId);
	}

	public ElGamalPrivateKey getCcrjChoiceReturnCodesEncryptionSecretKey(final String electionEventId, final String verificationCardSetId)
			throws KeyManagementException {
		return keysManager.getCcrjChoiceReturnCodesEncryptionSecretKey(electionEventId, verificationCardSetId);
	}

	public ElGamalPublicKey getCcrjChoiceReturnCodesEncryptionPublicKey(final String electionEventId, final String verificationCardSetId)
			throws KeyManagementException {
		return keysManager.getCcrjChoiceReturnCodesEncryptionPublicKey(electionEventId, verificationCardSetId);
	}

	public ZpSubgroup getMathematicalGroup(final String electionEventId, final String verificationCardSetId) throws KeyManagementException {
		return (ZpSubgroup) keysManager.getEncryptionParameters(electionEventId, verificationCardSetId).getGroup();
	}

	public X509Certificate getPlatformCACertificate() {
		return keysManager.getPlatformCACertificate();
	}
}
