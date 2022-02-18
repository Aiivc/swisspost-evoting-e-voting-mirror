/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.configuration.core.export.rest.assembly;

import org.springframework.stereotype.Component;

import ch.post.it.evoting.backoffice.election.information.model.entity.ElectionEvent;
import ch.post.it.evoting.backoffice.election.information.model.entity.EncryptionParameters;
import ch.post.it.evoting.configuration.core.commons.logging.LogUtil;
import ch.post.it.evoting.configuration.core.export.rest.resource.EncryptionParametersExportResource;

/**
 * The Class EncryptionParametersExportResourceBuilder.
 */
@Component
class EncryptionParametersExportResourceBuilder {

	/**
	 * Builds the Encryption Parameters Export Resource.
	 *
	 * @param electionEvent the election event
	 * @return the encryption parameters export resource
	 */
	public EncryptionParametersExportResource build(final ElectionEvent electionEvent) {

		LogUtil.info("Building EncryptionParametersExportResource...");

		final EncryptionParametersExportResource encryptionParametersExportResource = new EncryptionParametersExportResource();

		final EncryptionParameters encryptionParameters = electionEvent.getEncryptionParameters();

		encryptionParametersExportResource.setP(encryptionParameters.getEncryptionParameterP());
		encryptionParametersExportResource.setQ(encryptionParameters.getEncryptionParameterQ());
		encryptionParametersExportResource.setG(encryptionParameters.getEncryptionParameterG());

		return encryptionParametersExportResource;
	}
}
