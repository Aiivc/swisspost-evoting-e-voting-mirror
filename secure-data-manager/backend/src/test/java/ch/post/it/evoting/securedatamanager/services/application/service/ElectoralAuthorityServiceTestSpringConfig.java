/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */

package ch.post.it.evoting.securedatamanager.services.application.service;

import static org.mockito.Mockito.mock;

import java.security.NoSuchProviderException;
import java.security.cert.CertificateException;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import ch.post.it.evoting.securedatamanager.commons.PathResolver;
import ch.post.it.evoting.securedatamanager.config.commons.utils.SignatureVerifier;
import ch.post.it.evoting.securedatamanager.config.shares.shares.handler.CreateSharesHandler;
import ch.post.it.evoting.securedatamanager.config.shares.shares.handler.StatelessReadSharesHandler;
import ch.post.it.evoting.securedatamanager.services.application.config.SmartCardConfig;
import ch.post.it.evoting.securedatamanager.services.domain.service.ElectoralAuthorityDataGeneratorService;
import ch.post.it.evoting.securedatamanager.services.domain.service.impl.CCPublicKeySignatureValidator;
import ch.post.it.evoting.securedatamanager.services.infrastructure.ballot.BallotRepository;
import ch.post.it.evoting.securedatamanager.services.infrastructure.ballotbox.BallotBoxRepository;
import ch.post.it.evoting.securedatamanager.services.infrastructure.electionevent.ElectionEventRepository;
import ch.post.it.evoting.securedatamanager.services.infrastructure.electoralauthority.ElectoralAuthorityRepository;
import ch.post.it.evoting.securedatamanager.services.infrastructure.service.ConfigurationEntityStatusService;
import ch.post.it.evoting.securedatamanager.services.infrastructure.votingcardset.VotingCardSetRepository;

@Configuration
public class ElectoralAuthorityServiceTestSpringConfig {

	@Bean
	public ElectoralAuthorityService electoralAuthorityService() {
		return new ElectoralAuthorityService();
	}

	@Bean
	public SmartCardConfig smartCardConfig() {
		return SmartCardConfig.SMART_CARD;
	}

	@Bean
	public ElectoralAuthorityRepository electoralAuthorityRepository() {
		return mock(ElectoralAuthorityRepository.class);
	}

	@Bean
	public ElectionEventRepository electionEventRepository() {
		return mock(ElectionEventRepository.class);
	}

	@Bean
	public CreateSharesHandler createSharesHandler() {
		return mock(CreateSharesHandler.class);
	}

	@Bean
	public StatelessReadSharesHandler statelessReadSharesHandler() {
		return mock(StatelessReadSharesHandler.class);
	}

	@Bean
	public ConfigurationEntityStatusService configurationEntityStatusService() {
		return mock(ConfigurationEntityStatusService.class);
	}

	@Bean
	public BallotRepository ballotRepository() {
		return mock(BallotRepository.class);
	}

	@Bean
	public BallotBoxRepository ballotBoxRepository() {
		return mock(BallotBoxRepository.class);
	}

	@Bean
	public VotingCardSetRepository votingCardSetRepository() {
		return mock(VotingCardSetRepository.class);
	}

	@Bean
	public ElectoralAuthorityDataGeneratorService electoralAuthorityDataGeneratorService() {
		return mock(ElectoralAuthorityDataGeneratorService.class);
	}

	@Bean
	public PathResolver pathResolver() {
		return mock(PathResolver.class);
	}

	@Bean
	public PlatformRootCAService platformRootCAService() {
		return mock(PlatformRootCAService.class);
	}

	@Bean
	public CCPublicKeySignatureValidator cCPublicKeySignatureValidator() {
		return mock(CCPublicKeySignatureValidator.class);
	}

	@Bean
	public ControlComponentKeysAccessorService controlComponentKeysAccessorService() {
		return mock(ControlComponentKeysAccessorService.class);
	}

	@Bean
	public SignaturesVerifierService signaturesVerifierService() {
		return mock(SignaturesVerifierService.class);
	}

	@Bean
	public SignatureVerifier signatureVerifier() throws CertificateException, NoSuchProviderException {
		return new SignatureVerifier();
	}

	@Bean
	public HashService hashService() {
		return mock(HashService.class);
	}
}
