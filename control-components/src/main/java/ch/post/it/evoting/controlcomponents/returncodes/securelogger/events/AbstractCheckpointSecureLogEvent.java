/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.controlcomponents.returncodes.securelogger.events;

import java.util.Base64;
import java.util.SortedMap;

import org.apache.logging.log4j.core.LogEvent;

public class AbstractCheckpointSecureLogEvent extends AbstractSecureLogEvent {
	protected static final Base64.Encoder ENCODER = Base64.getEncoder();

	protected AbstractCheckpointSecureLogEvent(final LogEvent delegate, final SortedMap<SecureLogProperty, String> properties) {
		super(delegate, properties);
	}

	public abstract static class Builder<B extends Builder<B>> {
		protected LogEvent delegate;
		protected String encryptedHmacKey;
		protected String lines;
		protected String hmac;
		protected String signature;

		B withDelegate(final LogEvent delegate) {
			this.delegate = delegate;
			return asBuilder();
		}

		B withEncryptedHmacKey(final byte[] encryptedHmacKey) {
			this.encryptedHmacKey = ENCODER.encodeToString(encryptedHmacKey);
			return asBuilder();
		}

		B withLines(final int lines) {
			this.lines = Integer.toString(lines);
			return asBuilder();
		}

		B withHmac(final byte[] hmac) {
			this.hmac = ENCODER.encodeToString(hmac);
			return asBuilder();
		}

		B withSignature(final byte[] signature) {
			this.signature = ENCODER.encodeToString(signature);
			return asBuilder();
		}

		public B asBuilder() {
			return (B) this;
		}

	}
}
