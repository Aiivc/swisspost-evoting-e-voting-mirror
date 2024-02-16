/*
 * (c) Copyright 2024 Swiss Post Ltd.
 */
package ch.post.it.evoting.tools.xmlsignature;

import java.nio.file.Path;
import java.util.Arrays;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.annotation.AnnotationConfigApplicationContext;

import com.google.common.annotations.VisibleForTesting;

import ch.post.it.evoting.cryptoprimitives.signing.SignatureKeystore;
import ch.post.it.evoting.evotinglibraries.xml.XmlSigner;

public class XmlSignatureCommandLine {

	private static final Logger LOGGER = LoggerFactory.getLogger(XmlSignatureCommandLine.class);
	private static final String USAGE_TEXT = "Usage : java -Ddirect.trust.keystore.location=<direct-trust-keystoreFile> "
			+ "-Ddirect.trust.keystore.password.location=<direct-trust-passFile> -jar xml-signature.jar <"
			+ String.join("|", Arrays.stream(Signer.values()).map(Signer::name).toList())
			+ "> <"
			+ String.join("|", Arrays.stream(Action.values()).map(Action::name).toList())
			+ "> <filePath>";

	public void run(final String... args) {
		final boolean isExistingSigner = args.length > 0 && Arrays.stream(Signer.values()).anyMatch(s -> s.name().equals(args[0]));
		final boolean isExistingAction = args.length > 1 && Arrays.stream(Action.values()).anyMatch(a -> a.name().equals(args[1]));
		if (!isExistingSigner || !isExistingAction || args.length != 3) {
			LOGGER.error(USAGE_TEXT);
			new Result(false, USAGE_TEXT).logAsJson();
			return;
		}

		try {
			// Extract arguments.
			final Signer signer = Signer.valueOf(args[0]);
			final Action action = Action.valueOf(args[1]);
			final Path filePath = Path.of(args[2]);

			// Prepare Spring configurations accordingly to what action will be executed.
			if (Action.SIGN.equals(action)) {
				System.setProperty("direct.trust.signingAlias", signer.getSigningAlias().name());
			}
			final XmlSigner<?> xmlSigner = signer.getSignerClass()
					.getDeclaredConstructor(SignatureKeystore.class)
					.newInstance(getSignatureKeystore());

			// Apply action by signer.
			final Result result = action.apply(xmlSigner, filePath);

			result.logAsJson();

			if (result.signatureVerified()) {
				LOGGER.info("The action has finished successfully. [signer: {}, action: {}, filePath: {}]", signer, action, filePath);
			} else {
				LOGGER.error("The action failed. [signer: {}, action: {}, filePath: {}]", signer, action, filePath);
			}
		} catch (final Exception e) {
			LOGGER.error("Unable to process the requested action.", e);
			new Result(false, e.getMessage()).logAsJson();
		}
	}

	@VisibleForTesting
	protected SignatureKeystore getSignatureKeystore() {
		final AnnotationConfigApplicationContext context = new AnnotationConfigApplicationContext(XmlSignatureApplication.class.getPackageName());
		return context.getBean(SignatureKeystore.class);
	}
}
