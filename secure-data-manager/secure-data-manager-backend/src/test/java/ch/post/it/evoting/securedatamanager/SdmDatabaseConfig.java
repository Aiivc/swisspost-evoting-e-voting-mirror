/*
 * (c) Copyright 2024 Swiss Post Ltd.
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

import ch.post.it.evoting.securedatamanager.online.process.download.DownloadEncryptedLongReturnCodeSharesService;
import ch.post.it.evoting.securedatamanager.online.process.download.DownloadVerificationCardSetService;
import ch.post.it.evoting.securedatamanager.setup.process.generate.EncryptedNodeLongReturnCodeSharesService;
import ch.post.it.evoting.securedatamanager.setup.process.generate.VerificationCardSetBallotBoxService;
import ch.post.it.evoting.securedatamanager.shared.process.BallotBoxService;
import ch.post.it.evoting.securedatamanager.shared.process.ConfigurationEntityStatusService;
import ch.post.it.evoting.securedatamanager.shared.process.ControlComponentCodeSharesPayloadFileRepository;
import ch.post.it.evoting.securedatamanager.shared.process.SetupComponentVerificationDataPayloadFileRepository;
import ch.post.it.evoting.securedatamanager.shared.process.VerificationCardSetRepository;

/**
 * MVC Configuration
 */
@Configuration
@ComponentScan(basePackages = { "ch.post.it.evoting.securedatamanager.shared" })
@PropertySource("classpath:config/application.properties")
@Profile("test")
public class SdmDatabaseConfig {

	@Value("${sdm.path.workspace}")
	private String workspace;

	@Bean
	public static PropertySourcesPlaceholderConfigurer propertiesResolver() {
		return new PropertySourcesPlaceholderConfigurer();
	}

	@Bean
	public DownloadVerificationCardSetService verificationCardSetDownloadService(
			final VerificationCardSetRepository verificationCardSetRepository,
			final ConfigurationEntityStatusService configurationEntityStatusService,
			final ControlComponentCodeSharesPayloadFileRepository controlComponentCodeSharesPayloadFileRepository,
			final DownloadEncryptedLongReturnCodeSharesService downloadEncryptedLongReturnCodeSharesService,
			final SetupComponentVerificationDataPayloadFileRepository setupComponentVerificationDataPayloadFileRepository) {
		return new DownloadVerificationCardSetService(false, verificationCardSetRepository, configurationEntityStatusService,
				controlComponentCodeSharesPayloadFileRepository, downloadEncryptedLongReturnCodeSharesService,
				setupComponentVerificationDataPayloadFileRepository);
	}

	@Bean
	public VerificationCardSetBallotBoxService verificationCardSetGenerateBallotService(
			final BallotBoxService ballotBoxService,
			final VerificationCardSetRepository verificationCardSetRepository) {
		return new VerificationCardSetBallotBoxService(ballotBoxService, verificationCardSetRepository);
	}

	@Bean
	public RestTemplate getRestTemplate() {
		return mock(RestTemplate.class);
	}

	@Bean
	EncryptedNodeLongReturnCodeSharesService encryptedNodeLongCodeSharesService() {
		return mock(EncryptedNodeLongReturnCodeSharesService.class);
	}

	@Bean
	DownloadEncryptedLongReturnCodeSharesService encryptedLongReturnCodeSharesDownloadService() {
		return mock(DownloadEncryptedLongReturnCodeSharesService.class);
	}
}
