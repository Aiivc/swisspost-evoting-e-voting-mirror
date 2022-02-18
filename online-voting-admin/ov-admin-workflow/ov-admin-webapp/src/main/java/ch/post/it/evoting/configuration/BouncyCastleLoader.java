/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */

package ch.post.it.evoting.configuration;

import java.security.Security;

import org.apache.logging.log4j.LogManager;
import org.bouncycastle.jce.provider.BouncyCastleProvider;

public class BouncyCastleLoader {
	static {
		Security.addProvider(new BouncyCastleProvider());
		LogManager.getLogger(BouncyCastleLoader.class).info("Added BouncyCastle as a security provider.");
	}

	private BouncyCastleLoader() {
	}
}
