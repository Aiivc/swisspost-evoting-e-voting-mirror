/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.domain.signers;

import ch.post.it.evoting.cryptoprimitives.domain.signature.Alias;
import ch.post.it.evoting.cryptoprimitives.signing.SignatureKeystore;
import ch.post.it.evoting.domain.ChannelSecurityContextData;
import ch.post.it.evoting.domain.XsdConstants;
import ch.post.it.evoting.domain.hashable.HashableSetupComponentConfigFactory;
import ch.post.it.evoting.domain.xmlns.evotingconfig.Configuration;

public class SetupComponentConfigSigner extends XmlSigner<Configuration> {

	public SetupComponentConfigSigner(final SignatureKeystore<Alias> signatureKeystore) {
		super(signatureKeystore,
				Configuration::setSignature,
				Configuration::getSignature,
				HashableSetupComponentConfigFactory::fromConfiguration,
				configuration -> ChannelSecurityContextData.setupComponentConfig(),
				Alias.SDM_CONFIG,
				Configuration.class,
				SetupComponentConfigSigner.class.getResource(XsdConstants.SETUP_COMPONENT_CONFIG_XSD));
	}
}
