/*
 * (c) Copyright 2021 Swiss Post Ltd.
 */
package ch.post.it.evoting.configuration.core.dataImport.service;

import java.util.stream.Stream;

import ch.post.it.evoting.configuration.core.dataImport.exception.FullElectionEventDataImportProxyException;
import ch.post.it.evoting.configuration.core.dataImport.rest.resource.EncriptionParametersImportRequest;
import ch.post.it.evoting.configuration.core.dataImport.rest.resource.FullElectionEventDataImportRequest;
import ch.post.it.evoting.configuration.core.dataImport.rest.resource.FullElectionEventImportResponse;

/**
 * The Interface FullElectionEventDataImportProxy.
 */
public interface FullElectionEventDataImportProxy {

	/**
	 * Store imported data.
	 *
	 * @param fullElectionEventDataImportRequest the full election event data import request
	 * @param encriptionParametersImportRequest  the p,q,g and seed values
	 * @param representationsFile
	 * @param representationsFileSignature
	 * @param encryptionParametersJWTFile
	 * @return the full election event import response
	 * @throws FullElectionEventDataImportProxyException the full election event data import proxy
	 *                                                   exception
	 */
	FullElectionEventImportResponse storeImportedData(final FullElectionEventDataImportRequest fullElectionEventDataImportRequest,
			final EncriptionParametersImportRequest encriptionParametersImportRequest, final Stream<String> representations,
			final byte[] representationsFile, final byte[] representationsFileSignature, final byte[] encryptionParametersJWTFile)
			throws FullElectionEventDataImportProxyException;
}
