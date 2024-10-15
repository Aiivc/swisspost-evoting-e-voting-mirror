/*
 * (c) Copyright 2024 Swiss Post Ltd.
 */
package ch.post.it.evoting.tools.xmlsignature;

import static ch.post.it.evoting.tools.xmlsignature.XmlSignatureCommandLineConstants.CONFIGURATION_ANONYMIZED_INVALID_SIGNATURE_XML_PATH;
import static ch.post.it.evoting.tools.xmlsignature.XmlSignatureCommandLineConstants.CONFIGURATION_ANONYMIZED_XML;
import static ch.post.it.evoting.tools.xmlsignature.XmlSignatureCommandLineConstants.CONFIGURATION_ANONYMIZED_XML_PATH;
import static ch.post.it.evoting.tools.xmlsignature.XmlSignatureCommandLineConstants.EVOTING_PRINT_INVALID_SIGNATURE_XML_PATH;
import static ch.post.it.evoting.tools.xmlsignature.XmlSignatureCommandLineConstants.EVOTING_PRINT_XML_PATH;
import static ch.post.it.evoting.tools.xmlsignature.XmlSignatureCommandLineConstants.FAILURE_LOG_PREFIX;
import static ch.post.it.evoting.tools.xmlsignature.XmlSignatureCommandLineConstants.SUCCESS_LOG_PREFIX;
import static java.nio.file.StandardCopyOption.REPLACE_EXISTING;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.net.URISyntaxException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Objects;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.CleanupMode;
import org.junit.jupiter.api.io.TempDir;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import ch.qos.logback.classic.Logger;
import ch.qos.logback.classic.spi.ILoggingEvent;
import ch.qos.logback.core.read.ListAppender;

@SpringBootTest(properties = {
		"direct.trust.keystore.location=src/test/resources/direct-trust/canton/signing_keystore_canton.p12",
		"direct.trust.keystore.password.location=src/test/resources/direct-trust/canton/signing_pw_canton.txt"
})
@DisplayName("XmlSignatureCommandLine with keystore with private key calling")
class PrivateKeyXmlSignatureCommandLineIT {

	private static final Logger LOGGER = (Logger) LoggerFactory.getLogger(XmlSignatureCommandLine.class);

	@Autowired
	private XmlSignatureCommandLine xmlSignatureCommandLine;

	@TempDir(cleanup = CleanupMode.ALWAYS)
	private Path signFolder;
	private ListAppender<ILoggingEvent> logAppender;
	private Path configurationAnonymized;

	@BeforeEach
	void setUp() throws IOException, URISyntaxException {
		configurationAnonymized = Paths.get(Objects.requireNonNull(this.getClass().getResource(CONFIGURATION_ANONYMIZED_XML_PATH)).toURI());
		Files.copy(configurationAnonymized, signFolder.resolve(CONFIGURATION_ANONYMIZED_XML), REPLACE_EXISTING);

		logAppender = new ListAppender<>();
		logAppender.start();
		LOGGER.addAppender(logAppender);
	}

	@Test
	@DisplayName("sign configuration-anonymized logs success")
	void signConfigurationAnonymizedLogsSuccess() {
		final Path filePath = signFolder.resolve(CONFIGURATION_ANONYMIZED_XML);

		xmlSignatureCommandLine.run(SupportedFileType.CONFIG.name(), Action.SIGN.name(), filePath.toString());
		assertTrue(logAppender.list.stream()
				.map(ILoggingEvent::getMessage)
				.anyMatch(message -> message.startsWith(SUCCESS_LOG_PREFIX)));
	}

	@Test
	@DisplayName("verify with valid configuration-anonymized signature logs success")
	void verifyValidConfigurationAnonymizedSignatureLogsSuccess() throws URISyntaxException {
		xmlSignatureCommandLine.run(SupportedFileType.CONFIG.name(), Action.VERIFY.name(), configurationAnonymized.toString());
		assertTrue(logAppender.list.stream()
				.map(ILoggingEvent::getMessage)
				.anyMatch(message -> message.startsWith(SUCCESS_LOG_PREFIX)));
	}

	@Test
	@DisplayName("verify with valid evoting-print signature logs success")
	void verifyValidEvotingPrintLogsSuccess() throws URISyntaxException {
		final Path filePath = Paths.get(Objects.requireNonNull(this.getClass().getResource(EVOTING_PRINT_XML_PATH)).toURI());

		xmlSignatureCommandLine.run(SupportedFileType.PRINT.name(), Action.VERIFY.name(), filePath.toString());
		assertTrue(logAppender.list.stream()
				.map(ILoggingEvent::getMessage)
				.anyMatch(message -> message.startsWith(SUCCESS_LOG_PREFIX)));
	}

	@Test
	@DisplayName("verify with invalid configuration-anonymized signature logs failure")
	void verifyInvalidSignatureConfigurationAnonymizedLogsFailure() throws URISyntaxException {
		final Path filePath = Paths.get(
				Objects.requireNonNull(this.getClass().getResource(CONFIGURATION_ANONYMIZED_INVALID_SIGNATURE_XML_PATH)).toURI());

		xmlSignatureCommandLine.run(SupportedFileType.CONFIG.name(), Action.VERIFY.name(), filePath.toString());

		assertTrue(logAppender.list.stream()
				.map(ILoggingEvent::getMessage)
				.anyMatch(message -> message.startsWith(FAILURE_LOG_PREFIX)));
	}

	@Test
	@DisplayName("verify with invalid evoting-print signature logs failure")
	void verifyInvalidEvotingPrintSignatureLogsFailure() throws URISyntaxException {
		final Path filePath = Paths.get(
				Objects.requireNonNull(this.getClass().getResource(EVOTING_PRINT_INVALID_SIGNATURE_XML_PATH)).toURI());

		xmlSignatureCommandLine.run(SupportedFileType.PRINT.name(), Action.VERIFY.name(), filePath.toString());

		assertTrue(logAppender.list.stream()
				.map(ILoggingEvent::getMessage)
				.anyMatch(message -> message.startsWith(FAILURE_LOG_PREFIX)));
	}
}
