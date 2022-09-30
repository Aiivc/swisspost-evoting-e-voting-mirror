/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.tools.xmlsigner.signers;

import org.springframework.stereotype.Component;

import ch.post.it.evoting.cryptoprimitives.domain.signature.Alias;
import ch.post.it.evoting.cryptoprimitives.signing.SignatureKeystore;
import ch.post.it.evoting.domain.ChannelSecurityContextData;
import ch.post.it.evoting.domain.hashable.HashableContestConfigurationFactory;
import ch.post.it.evoting.domain.xmlns.evotingconfig.Configuration;

@Component
public class ConfigurationSigner extends XmlSigner<Configuration> {

	public ConfigurationSigner(final SignatureKeystore<Alias> signatureKeystore) {
		super(signatureKeystore,
				Configuration::setSignature,
				Configuration::getSignature,
				HashableContestConfigurationFactory::fromConfiguration,
				configuration -> ChannelSecurityContextData.setupComponentConfig(),
				Alias.SDM_CONFIG);
	}
}
