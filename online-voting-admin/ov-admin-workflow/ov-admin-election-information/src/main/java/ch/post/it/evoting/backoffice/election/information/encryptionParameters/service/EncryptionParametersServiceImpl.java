/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.backoffice.election.information.encryptionParameters.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import ch.post.it.evoting.backoffice.election.information.commons.application.ActionOnResource;
import ch.post.it.evoting.backoffice.election.information.commons.logging.LogUtil;
import ch.post.it.evoting.backoffice.election.information.model.entity.EncryptionParameters;
import ch.post.it.evoting.backoffice.election.information.model.repository.EncryptionParametersRepository;

/**
 * The Class EncryptionParametersServiceImpl.
 */
@Service
public class EncryptionParametersServiceImpl implements EncryptionParametersService {

	@Autowired
	private EncryptionParametersRepository encryptionParametersRepository;

	@Override
	public void storeEncryptionParameteres(final EncryptionParameters encryptionParameters) {
		LogUtil.debug(ActionOnResource.CREATE, "Creating encryption parameters...");
		encryptionParametersRepository.save(encryptionParameters);
	}
}
