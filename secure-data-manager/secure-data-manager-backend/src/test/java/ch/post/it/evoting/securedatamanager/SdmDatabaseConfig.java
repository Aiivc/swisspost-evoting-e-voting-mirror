/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.securedatamanager;

import static org.mockito.Mockito.mock;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;
import org.springframework.context.annotation.PropertySource;
import org.springframework.context.support.PropertySourcesPlaceholderConfigurer;
import org.springframework.web.client.RestTemplate;

import ch.post.it.evoting.securedatamanager.online.service.EncryptedLongReturnCodeSharesService;
import ch.post.it.evoting.securedatamanager.online.service.VotingCardSetDownloadService;
import ch.post.it.evoting.securedatamanager.setup.service.BallotDataGeneratorService;
import ch.post.it.evoting.securedatamanager.setup.service.ElectionEventDataGeneratorService;
import ch.post.it.evoting.securedatamanager.setup.service.EncryptedNodeLongReturnCodeSharesService;
import ch.post.it.evoting.securedatamanager.setup.service.ReturnCodesPayloadsGeneratedService;
import ch.post.it.evoting.securedatamanager.setup.service.VotingCardSetGenerateBallotService;
import ch.post.it.evoting.securedatamanager.setup.service.VotingCardSetGenerateService;
import ch.post.it.evoting.securedatamanager.setup.service.VotingCardSetSignService;
import ch.post.it.evoting.securedatamanager.shared.repository.BallotBoxRepository;
import ch.post.it.evoting.securedatamanager.shared.repository.SetupComponentVerificationDataPayloadFileRepository;
import ch.post.it.evoting.securedatamanager.shared.service.ConfigurationEntityStatusService;
import ch.post.it.evoting.securedatamanager.shared.service.IdleStatusService;
import ch.post.it.evoting.securedatamanager.shared.service.PathResolver;

/**
 * MVC Configuration
 */
@Configuration
@ComponentScan(basePackages = { "ch.post.it.evoting.securedatamanager.shared" })
@PropertySource("classpath:config/application.properties")
@Profile("test")
public class SdmDatabaseConfig {

	@Value("${sdm.workspace}")
	private String workspace;

	@Bean
	public static PropertySourcesPlaceholderConfigurer propertiesResolver() {
		return new PropertySourcesPlaceholderConfigurer();
	}

	@Bean
	public PathResolver pathResolver() {
		return new PathResolver(workspace);
	}

	@Bean
	public VotingCardSetDownloadService votingCardSetDownloadService(
			final PathResolver pathResolver,
			final IdleStatusService idleStatusService,
			final EncryptedLongReturnCodeSharesService encryptedLongReturnCodeSharesService,
			final ConfigurationEntityStatusService configurationEntityStatusService,
			final SetupComponentVerificationDataPayloadFileRepository setupComponentVerificationDataPayloadFileRepository) {
		return new VotingCardSetDownloadService(pathResolver, idleStatusService, encryptedLongReturnCodeSharesService,
				configurationEntityStatusService, setupComponentVerificationDataPayloadFileRepository);
	}

	@Bean
	public VotingCardSetGenerateBallotService votingCardSetGenerateBallotService(
			final BallotBoxRepository ballotBoxRepository,
			final BallotDataGeneratorService ballotDataGeneratorService,
			final ConfigurationEntityStatusService configurationEntityStatusService) {
		return new VotingCardSetGenerateBallotService(ballotBoxRepository, ballotDataGeneratorService, configurationEntityStatusService);
	}

	@Bean
	public VotingCardSetGenerateService votingCardSetGenerateService(
			final IdleStatusService idleStatusService,
			final ConfigurationEntityStatusService configurationEntityStatusService,
			final ReturnCodesPayloadsGeneratedService returnCodesPayloadsGeneratedService,
			final VotingCardSetGenerateBallotService votingCardSetGenerateBallotService) {
		return new VotingCardSetGenerateService(idleStatusService, configurationEntityStatusService, votingCardSetGenerateBallotService,
				returnCodesPayloadsGeneratedService);
	}

	@Bean
	public VotingCardSetSignService votingCardSetSignService(
			final ConfigurationEntityStatusService configurationEntityStatusService) {
		return new VotingCardSetSignService(configurationEntityStatusService);
	}

	@Bean
	public BallotDataGeneratorService getBallotDataGeneratorService() {
		return mock(BallotDataGeneratorService.class);
	}

	@Bean
	public ElectionEventDataGeneratorService getElectionEventDataGeneratorService() {
		return mock(ElectionEventDataGeneratorService.class);
	}

	@Bean
	public RestTemplate getRestTemplate() {
		return mock(RestTemplate.class);
	}

	@Bean
	EncryptedNodeLongReturnCodeSharesService encryptedNodeLongCodeSharesService() {
		return mock(EncryptedNodeLongReturnCodeSharesService.class);
	}
}
