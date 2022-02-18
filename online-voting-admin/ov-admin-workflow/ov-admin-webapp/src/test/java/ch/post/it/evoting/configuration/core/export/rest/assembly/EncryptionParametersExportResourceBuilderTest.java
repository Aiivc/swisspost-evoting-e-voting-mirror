/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.configuration.core.export.rest.assembly;

import static org.junit.Assert.assertEquals;

import org.junit.Test;

import ch.post.it.evoting.backoffice.election.information.model.entity.ElectionEvent;
import ch.post.it.evoting.backoffice.election.information.model.entity.EncryptionParameters;
import ch.post.it.evoting.configuration.core.export.rest.resource.EncryptionParametersExportResource;

/**
 * The Class EncryptionParametersExportResourceBuilderTest.
 */
public class EncryptionParametersExportResourceBuilderTest {

	/**
	 * The class under test.
	 */
	private final EncryptionParametersExportResourceBuilder classUnderTest = new EncryptionParametersExportResourceBuilder();

	/**
	 * Test build.
	 */
	@Test
	public void testBuild() {

		/* Preparation */
		final EncryptionParameters encryptionParameters = new EncryptionParameters();
		encryptionParameters.setEncryptionParameterP("encP");
		encryptionParameters.setEncryptionParameterQ("encQ");
		encryptionParameters.setEncryptionParameterG("encG");

		final ElectionEvent ee = new ElectionEvent();
		ee.setEncryptionParameters(encryptionParameters);

		/* Execution */
		final EncryptionParametersExportResource encryptionParametersExportResource = classUnderTest.build(ee);

		/* Verifications */
		assertEquals("encP", encryptionParametersExportResource.getP());
		assertEquals("encQ", encryptionParametersExportResource.getQ());
		assertEquals("encG", encryptionParametersExportResource.getG());
	}
}
