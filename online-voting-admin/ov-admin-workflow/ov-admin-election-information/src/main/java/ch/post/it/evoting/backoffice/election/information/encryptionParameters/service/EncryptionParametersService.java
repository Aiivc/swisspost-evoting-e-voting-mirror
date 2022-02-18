/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.backoffice.election.information.encryptionParameters.service;

import ch.post.it.evoting.backoffice.election.information.model.entity.EncryptionParameters;

/**
 * The Interface EncryptionParametersService.
 */
public interface EncryptionParametersService {

	/**
	 * Store election event encryptionParameters.
	 *
	 * @param encryptionParameters the election event encryptionParameters
	 */
	void storeEncryptionParameteres(EncryptionParameters encryptionParameters);

}
