/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.controlcomponents.returncodes.voting.sendvote;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.any;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.timeout;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.math.BigInteger;
import java.net.URISyntaxException;
import java.net.URL;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.security.KeyManagementException;
import java.security.KeyPair;
import java.security.KeyPairGenerator;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.security.cert.CertificateFactory;
import java.security.cert.X509Certificate;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.time.temporal.ChronoUnit;
import java.util.Arrays;
import java.util.Date;
import java.util.Optional;
import java.util.UUID;

import org.bouncycastle.asn1.x500.X500Name;
import org.bouncycastle.asn1.x509.SubjectPublicKeyInfo;
import org.bouncycastle.cert.X509v3CertificateBuilder;
import org.bouncycastle.operator.ContentSigner;
import org.bouncycastle.operator.jcajce.JcaContentSignerBuilder;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.MethodOrderer;
import org.junit.jupiter.api.Order;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestMethodOrder;
import org.springframework.amqp.core.Message;
import org.springframework.amqp.core.MessageProperties;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.boot.test.mock.mockito.SpyBean;

import com.fasterxml.jackson.databind.ObjectMapper;

import ch.post.it.evoting.controlcomponents.keymanagement.ElectionSigningKeysService;
import ch.post.it.evoting.controlcomponents.keymanagement.KeysManager;
import ch.post.it.evoting.controlcomponents.returncodes.voting.VotingIntegrationTestBase;
import ch.post.it.evoting.cryptolib.api.exceptions.GeneralCryptoLibException;
import ch.post.it.evoting.cryptolib.elgamal.bean.ElGamalEncryptionParameters;
import ch.post.it.evoting.distributedprocessing.commands.Command;
import ch.post.it.evoting.distributedprocessing.commands.CommandId;
import ch.post.it.evoting.distributedprocessing.commands.CommandService;
import ch.post.it.evoting.domain.election.model.messaging.PayloadSignatureException;
import ch.post.it.evoting.domain.returncodes.Context;
import ch.post.it.evoting.domain.returncodes.PartiallyDecryptedEncryptedPCCPayload;

@DisplayName("PartialDecryptConsumer consuming")
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
class PartialDecryptConsumerIT extends VotingIntegrationTestBase {

	private static byte[] encryptedVotePayloadBytes;
	private static PartiallyDecryptedEncryptedPCCPayload partiallyDecryptedEncryptedPCCPayload;
	private static ElGamalEncryptionParameters elGamalEncryptionParameters;
	private static String firstRequestUUID;

	@Value("${nodeID}")
	private int nodeId;

	@Autowired
	private RabbitTemplate rabbitTemplate;

	@SpyBean
	private PartialDecryptConsumer partialDecryptConsumer;

	@SpyBean
	private KeysManager keysManager;

	@SpyBean
	private CommandService commandService;

	@MockBean
	private ElectionSigningKeysService electionSigningKeysService;

	@MockBean
	private PartialDecryptService partialDecryptService;

	@BeforeAll
	static void setUpAll(
			@Autowired
			final ObjectMapper objectMapper) throws IOException, GeneralCryptoLibException, URISyntaxException {

		// Request payload.
		final Path encryptedVotePayloadPath = Paths.get(
				PartialDecryptConsumerIT.class.getResource("/voting/sendvote/encrypted-verifiable-vote.json").toURI());

		encryptedVotePayloadBytes = Files.readAllBytes(encryptedVotePayloadPath);

		// Response from PartialDecryptService.
		final URL partiallyDecryptedPCCPayloadUrl = PartialDecryptConsumerIT.class.getResource(
				"/voting/sendvote/partially-decrypted-encrypted-pcc.json");
		partiallyDecryptedEncryptedPCCPayload = objectMapper.readValue(partiallyDecryptedPCCPayloadUrl, PartiallyDecryptedEncryptedPCCPayload.class);

		// Must match the group in the json.
		elGamalEncryptionParameters = new ElGamalEncryptionParameters(BigInteger.valueOf(59), BigInteger.valueOf(29), BigInteger.valueOf(3));

		// UUID of the first request received.
		firstRequestUUID = UUID.randomUUID().toString();
	}

	@Test
	@Order(0)
	@DisplayName("a request for the first time perform calculation")
	void firstTimeCommand() throws IOException, GeneralCryptoLibException, KeyManagementException, NoSuchAlgorithmException {
		when(partialDecryptService.performPartialDecrypt(any())).thenReturn(
				partiallyDecryptedEncryptedPCCPayload.getPartiallyDecryptedEncryptedPCC());

		doReturn(elGamalEncryptionParameters).when(keysManager).getEncryptionParameters(electionEventId, verificationCardSetId);

		final KeyPair keyPair = KeyPairGenerator.getInstance("RSA").generateKeyPair();
		doReturn(keyPair.getPrivate()).when(electionSigningKeysService).getElectionSigningPrivateKey(electionEventId);

		final X509Certificate x509Certificate = generateTestCertificate();
		doReturn(new X509Certificate[] { x509Certificate }).when(electionSigningKeysService).getElectionSigningCertificateChain(electionEventId);

		// Send to request queue the EncryptedVerifiableVotePayload.
		final MessageProperties messageProperties = new MessageProperties();
		final String correlationId = firstRequestUUID;
		messageProperties.setCorrelationId(correlationId);

		final Message message = new Message(encryptedVotePayloadBytes, messageProperties);
		rabbitTemplate.send(RABBITMQ_EXCHANGE, PARTIAL_DECRYPT_REQUEST_QUEUE, message);

		// Verifications.
		final Message responseMessage = rabbitTemplate.receive(PARTIAL_DECRYPT_RESPONSE_QUEUE, 5000);
		assertNotNull(responseMessage);
		assertEquals(correlationId, responseMessage.getMessageProperties().getCorrelationId());

		verify(commandService, times(1)).saveRequest(any(), any());
		verify(commandService, times(1)).saveResponse(any(), any());
		verify(partialDecryptService, times(1)).performPartialDecrypt(any());

		final String contextId = String.join("-", Arrays.asList(electionEventId, verificationCardSetId, verificationCardId));
		final CommandId commandId = new CommandId()
				.setContextId(contextId)
				.setContext(Context.VOTING_RETURN_CODES_PARTIAL_DECRYPT_PCC.toString())
				.setCorrelationId(correlationId)
				.setNodeId(nodeId)
				.createCommandId();
		final Optional<Command> command = commandService.findIdenticalCommand(commandId);
		assertTrue(command.isPresent());
		assertNotNull(command.get().getResponsePayload());
	}

	@Test
	@Order(1)
	@DisplayName("an identical command does not save request/response and sends previous response")
	void sendPreviousResponseWithIdenticalCommand() throws KeyManagementException {
		doReturn(elGamalEncryptionParameters).when(keysManager).getEncryptionParameters(electionEventId, verificationCardSetId);

		// Send to request queue the EncryptedVerifiableVotePayload.
		final MessageProperties messageProperties = new MessageProperties();
		messageProperties.setCorrelationId(firstRequestUUID);

		final Message message = new Message(encryptedVotePayloadBytes, messageProperties);
		rabbitTemplate.send(RABBITMQ_EXCHANGE, PARTIAL_DECRYPT_REQUEST_QUEUE, message);

		// Verifications.
		final Message responseMessage = rabbitTemplate.receive(PARTIAL_DECRYPT_RESPONSE_QUEUE, 5000);
		assertNotNull(responseMessage);
		assertEquals(firstRequestUUID, responseMessage.getMessageProperties().getCorrelationId());

		verify(commandService, times(0)).saveRequest(any(), any());
		verify(commandService, times(0)).saveResponse(any(), any());
	}

	@Test
	@Order(2)
	@DisplayName("an identical command but different payload is rejected")
	void rejectIdenticalCommandDifferentPayload()
			throws KeyManagementException, IOException, URISyntaxException, InterruptedException, GeneralCryptoLibException,
			PayloadSignatureException {
		doReturn(elGamalEncryptionParameters).when(keysManager).getEncryptionParameters(electionEventId, verificationCardSetId);

		// Payload with same ids but a different encrypted vote.
		final Path encryptedVotePayloadPath = Paths.get(
				PartialDecryptConsumerIT.class.getResource("/voting/sendvote/encrypted-verifiable-vote-2.json").toURI());
		final byte[] differentPayloadBytes = Files.readAllBytes(encryptedVotePayloadPath);

		// Send to request queue the EncryptedVerifiableVotePayload.
		final MessageProperties messageProperties = new MessageProperties();
		messageProperties.setCorrelationId(firstRequestUUID);

		final Message message = new Message(differentPayloadBytes, messageProperties);
		rabbitTemplate.send(RABBITMQ_EXCHANGE, PARTIAL_DECRYPT_REQUEST_QUEUE, message);

		verify(commandService, times(0)).saveRequest(any(), any());
		verify(commandService, times(0)).saveResponse(any(), any());
		verify(partialDecryptConsumer, timeout(5000).times(3)).onMessage(any());
	}

	private static X509Certificate generateTestCertificate() {
		try {
			final KeyPairGenerator keyPairGenerator = KeyPairGenerator.getInstance("RSA");
			final KeyPair keyPair = keyPairGenerator.generateKeyPair();

			final X500Name x500Name = new X500Name("CN=test.com, OU=test, O=test., L=test, ST=test, C=CA");
			final Date start = new Date();
			final Date until = Date.from(LocalDate.now().plus(365, ChronoUnit.DAYS).atStartOfDay().toInstant(ZoneOffset.UTC));
			final SubjectPublicKeyInfo subjectPublicKeyInfo = SubjectPublicKeyInfo.getInstance(keyPair.getPublic().getEncoded());

			final X509v3CertificateBuilder certificateBuilder = new X509v3CertificateBuilder(x500Name, new BigInteger(10, new SecureRandom()), start,
					until, x500Name, subjectPublicKeyInfo);

			final JcaContentSignerBuilder contentSignerBuilder = new JcaContentSignerBuilder("SHA256withRSA");
			final ContentSigner signer = contentSignerBuilder.build(keyPair.getPrivate());
			final byte[] certificateBytes = certificateBuilder.build(signer).getEncoded();

			final CertificateFactory certificateFactory = CertificateFactory.getInstance("X.509");

			return (X509Certificate) certificateFactory.generateCertificate(new ByteArrayInputStream(certificateBytes));
		} catch (Exception e) {
			throw new RuntimeException("Failed to generate X509Certificate.", e);
		}
	}

}
