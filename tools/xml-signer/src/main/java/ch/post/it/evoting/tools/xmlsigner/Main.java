/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.tools.xmlsigner;

import java.nio.file.Path;
import java.security.SignatureException;
import java.util.HashMap;

import javax.xml.bind.JAXBException;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.ApplicationContext;
import org.springframework.context.annotation.AnnotationConfigApplicationContext;

import ch.post.it.evoting.tools.xmlsigner.signers.ConfigurationSigner;
import ch.post.it.evoting.tools.xmlsigner.signers.XmlSigner;

public class Main {
	private static final HashMap<String, Class<? extends XmlSigner>> registeredSigners = new HashMap<>();
	private static final Logger log = LoggerFactory.getLogger(Main.class);

	static {
		registeredSigners.put("configuration", ConfigurationSigner.class);
	}

	private static final String USAGE_TEXT = "Usage : java -Ddirect.trust.keystore.location.config=<trusted-build-keystoreFile> -Ddirect.trust.keystore.password.location.config=<trusted-build-passFile> -jar xml-signer.jar <fileType> <sign|verify> <filePath>";

	public static void main(String[] args) throws JAXBException, SignatureException {
		ApplicationContext context = new AnnotationConfigApplicationContext("ch.post.it.evoting");

		Class<? extends XmlSigner> signer;
		if (args.length > 2 && (signer = registeredSigners.get(args[0])) != null) {
			var bean = context.getBean(signer);

			switch (args[1]) {
			case "sign" -> bean.sign(Path.of(args[2]));
			case "verify" -> log.info("verify : " + bean.verify(Path.of(args[2])));
			default -> log.error("Unknown action. Use sign or verify");
			}
		} else {
			log.error(USAGE_TEXT);
		}
	}
}
