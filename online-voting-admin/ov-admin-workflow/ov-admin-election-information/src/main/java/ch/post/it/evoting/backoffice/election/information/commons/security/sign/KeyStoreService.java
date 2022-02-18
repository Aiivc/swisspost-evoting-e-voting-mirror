/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.backoffice.election.information.commons.security.sign;

import java.security.PrivateKey;

import javax.annotation.PostConstruct;

import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Component;

import ch.post.it.evoting.backoffice.election.information.commons.logging.LogUtil;
import ch.post.it.evoting.cryptolib.api.exceptions.CryptoLibException;
import ch.post.it.evoting.cryptolib.stores.keystore.configuration.KeystoreReader;
import ch.post.it.evoting.cryptolib.stores.keystore.configuration.KeystoreReaderFactory;
import ch.post.it.evoting.cryptolib.stores.keystore.configuration.NodeIdentifier;

@Component
public class KeyStoreService {

	private final KeystoreReader keystoreReader = new KeystoreReaderFactory().getInstance();

	private String password;

	private PrivateKey key;

	@PostConstruct
	public void readPrivateKey() {
		LogUtil.info("Trying to get Private key from proper keystore to sign requests...");

		password = new String(OneTimeFileManager.getInstance().getPassword());
		if (StringUtils.isEmpty(password)) {
			LogUtil.warn("Unable to create request signing key, no password has been properly provided.");
			return;
		}
		key = this.keystoreReader.readSigningPrivateKey(NodeIdentifier.ADMIN_PORTAL, password);
		if (key == null) {
			LogUtil.error("Unable to load signing key.Wrong password maybe?");
			throw new CryptoLibException("Unable to load signing key.");
		}
	}

	public PrivateKey getPrivateKey() {
		return key;
	}
}
