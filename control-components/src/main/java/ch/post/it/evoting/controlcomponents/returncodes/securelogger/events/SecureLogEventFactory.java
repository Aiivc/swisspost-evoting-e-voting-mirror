/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.controlcomponents.returncodes.securelogger.events;

import org.apache.logging.log4j.core.LogEvent;

public class SecureLogEventFactory {
	private SecureLogEventFactory() {
		// Explicitly empty
	}

	public static RegularSecureLogEvent regularEvent(final LogEvent originalEvent, final byte[] hmac, final int lineCounter) {
		return RegularSecureLogEvent.newBuilder().withDelegate(originalEvent).withHMAC(hmac).withLineCounter(lineCounter).build();
	}

	public static FirstLineSecureLogEvent firstLineEvent(final LogEvent originalEvent, final byte[] encryptedHmacKey, final int lines, final byte[] hmac, final byte[] signature) {
		return FirstLineSecureLogEvent.newBuilder().withDelegate(originalEvent).withEncryptedHmacKey(encryptedHmacKey).withLines(lines).withHmac(hmac)
				.withSignature(signature).build();
	}

	public static CheckpointSecureLogEvent checkpointEvent(final LogEvent originalEvent, final byte[] previousHmac, final byte[] previousHmacKey,
			final byte[] encryptedHmacKey, final int lines, final byte[] hmac, final byte[] signature) {
		return CheckpointSecureLogEvent.newBuilder().withPreviousHmac(previousHmac).withPreviousHmacKey(previousHmacKey).withDelegate(originalEvent)
				.withEncryptedHmacKey(encryptedHmacKey).withLines(lines).withHmac(hmac).withSignature(signature).build();
	}
}
