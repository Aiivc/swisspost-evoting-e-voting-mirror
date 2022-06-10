/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.votingserver.commons.messaging;

import static java.text.MessageFormat.format;

import java.nio.ByteBuffer;

class CodecImpl implements Codec {

	private static final CodecImpl INSTANCE = new CodecImpl();
	private static final byte CONTENT_TYPE_BINARY = 0;

	private CodecImpl() {
	}

	public static CodecImpl getInstance() {
		return INSTANCE;
	}

	private static byte[] decodeBinary(ByteBuffer buffer) {
		byte[] message = new byte[buffer.remaining()];
		buffer.get(message);
		return message;
	}

	private static byte[] encodeBinary(byte[] message) {
		byte[] bytes = new byte[message.length + 1];
		System.arraycopy(message, 0, bytes, 1, message.length);
		bytes[0] = CONTENT_TYPE_BINARY;
		return bytes;
	}

	@Override
	public Object decode(byte[] bytes) throws InvalidMessageException {
		ByteBuffer buffer = ByteBuffer.wrap(bytes);
		if (!buffer.hasRemaining()) {
			throw new InvalidMessageException("Content type is missing.");
		}

		byte contentType = buffer.get();
		if (contentType == CONTENT_TYPE_BINARY) {
			return decodeBinary(buffer);
		} else {
			throw new InvalidMessageException(format("Unsupported content type ''{0}''", contentType));
		}

	}

	@Override
	public byte[] encode(Object message) throws InvalidMessageException {
		if (message instanceof byte[] messageBytes) {
			return encodeBinary(messageBytes);
		} else {
			throw new InvalidMessageException(format("Invalid message class ''{0}''", message.getClass()));
		}
	}
}
