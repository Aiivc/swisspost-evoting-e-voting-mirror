/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.cryptolib.elgamal.codec;

import java.math.BigInteger;
import java.nio.Buffer;
import java.nio.ByteBuffer;
import java.util.ArrayList;
import java.util.Base64;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;
import java.util.stream.Stream;

import ch.post.it.evoting.cryptolib.api.exceptions.GeneralCryptoLibException;
import ch.post.it.evoting.cryptolib.elgamal.bean.ElGamalCiphertext;
import ch.post.it.evoting.cryptolib.mathematical.groups.impl.ZpGroupElement;

/**
 * Implementation of {@link ElGamalCiphertextCodec}.
 */
public final class ElGamalCiphertextCodecImpl implements ElGamalCiphertextCodec {
	private static final ElGamalCiphertextCodecImpl INSTANCE = new ElGamalCiphertextCodecImpl();

	private ElGamalCiphertextCodecImpl() {
	}

	/**
	 * Returns the instance.
	 *
	 * @return the instance.
	 */
	public static ElGamalCiphertextCodecImpl getInstance() {
		return INSTANCE;
	}

	@Override
	public List<ElGamalCiphertext> decodeList(final String encoding) throws GeneralCryptoLibException {
		return new Decoder().decodeList(encoding);
	}

	@Override
	public Map<ElGamalCiphertext, ElGamalCiphertext> decodeMap(final String encoding) throws GeneralCryptoLibException {
		return new Decoder().decodeMap(encoding);
	}

	@Override
	public ElGamalCiphertext decodeSingle(final String encoding) throws GeneralCryptoLibException {
		return new Decoder().decodeSingle(encoding);
	}

	@Override
	public String encodeList(final List<ElGamalCiphertext> list) {
		return new Encoder().encodeList(list);
	}

	@Override
	public String encodeMap(final Map<ElGamalCiphertext, ElGamalCiphertext> map) {
		return new Encoder().encodeMap(map);
	}

	@Override
	public String encodeSingle(final ElGamalCiphertext values) {
		return new Encoder().encodeSingle(values);
	}

	private static class Decoder {
		private BigInteger[] bigIntegers;

		public List<ElGamalCiphertext> decodeList(final String encoding) throws GeneralCryptoLibException {
			final byte[] bytes = Base64.getDecoder().decode(encoding);
			final ByteBuffer buffer = ByteBuffer.wrap(bytes);
			decodeBigIntegers(buffer);
			final int size = decodeSize(buffer);
			final List<ElGamalCiphertext> list = new ArrayList<>(size);
			for (int i = 0; i < size; i++) {
				list.add(decodeElgamalComputationsValues(buffer));
			}
			return list;
		}

		public Map<ElGamalCiphertext, ElGamalCiphertext> decodeMap(final String encoding) throws GeneralCryptoLibException {
			final byte[] bytes = Base64.getDecoder().decode(encoding);
			final ByteBuffer buffer = ByteBuffer.wrap(bytes);
			decodeBigIntegers(buffer);
			final int size = decodeSize(buffer);
			final Map<ElGamalCiphertext, ElGamalCiphertext> map = new HashMap<>(size);
			for (int i = 0; i < size; i++) {
				final ElGamalCiphertext key = decodeElgamalComputationsValues(buffer);
				final ElGamalCiphertext value = decodeElgamalComputationsValues(buffer);
				map.put(key, value);
			}
			return map;
		}

		public ElGamalCiphertext decodeSingle(final String encoding) throws GeneralCryptoLibException {
			final byte[] bytes = Base64.getDecoder().decode(encoding);
			final ByteBuffer buffer = ByteBuffer.wrap(bytes);
			decodeBigIntegers(buffer);
			return decodeElgamalComputationsValues(buffer);
		}

		private void checkRemaining(final ByteBuffer buffer, final int required) throws GeneralCryptoLibException {
			if (buffer.remaining() < required) {
				throw new GeneralCryptoLibException("Not enough data to decode.");
			}
		}

		private BigInteger decodeBigInteger(final ByteBuffer buffer) throws GeneralCryptoLibException {
			final int size = decodeSize(buffer);
			checkRemaining(buffer, size);
			final byte[] bytes = new byte[size];
			buffer.get(bytes);
			return new BigInteger(bytes);
		}

		private int decodeBigIntegerIndex(final ByteBuffer buffer) throws GeneralCryptoLibException {
			return decodeInt(buffer);
		}

		private void decodeBigIntegers(final ByteBuffer buffer) throws GeneralCryptoLibException {
			final int size = decodeSize(buffer);
			bigIntegers = new BigInteger[size];
			for (int i = 0; i < size; i++) {
				bigIntegers[i] = decodeBigInteger(buffer);
			}
		}

		private ElGamalCiphertext decodeElgamalComputationsValues(final ByteBuffer buffer) throws GeneralCryptoLibException {
			final int size = decodeSize(buffer);
			final List<ZpGroupElement> elements = new ArrayList<>(size);
			for (int i = 0; i < size; i++) {
				elements.add(decodeZpGroupElement(buffer));
			}
			return new ElGamalCiphertext(elements);
		}

		private int decodeInt(final ByteBuffer buffer) throws GeneralCryptoLibException {
			checkRemaining(buffer, Integer.BYTES);
			return buffer.getInt();
		}

		private int decodeSize(final ByteBuffer buffer) throws GeneralCryptoLibException {
			return decodeInt(buffer);
		}

		private ZpGroupElement decodeZpGroupElement(final ByteBuffer buffer) throws GeneralCryptoLibException {
			final int p = decodeBigIntegerIndex(buffer);
			final int q = decodeBigIntegerIndex(buffer);
			final int value = decodeBigIntegerIndex(buffer);
			return new ZpGroupElement(bigIntegers[value], bigIntegers[p], bigIntegers[q]);
		}

	}

	private static class Encoder {
		private final Map<BigInteger, Integer> bigIntegers = new LinkedHashMap<>();

		private final List<ByteBuffer> bigIntegerBuffers = new LinkedList<>();

		private final List<ByteBuffer> valuesBuffers = new LinkedList<>();

		public String encodeList(final List<ElGamalCiphertext> list) {
			encodeSize(list.size());
			list.forEach(this::encodeElGamalComputationsValues);
			encodeBigIntegers();
			return Base64.getEncoder().encodeToString(getBytes());
		}

		public String encodeMap(final Map<ElGamalCiphertext, ElGamalCiphertext> map) {
			encodeSize(map.size());
			map.forEach((key, value) -> {
				encodeElGamalComputationsValues(key);
				encodeElGamalComputationsValues(value);
			});
			encodeBigIntegers();
			return Base64.getEncoder().encodeToString(getBytes());
		}

		public String encodeSingle(final ElGamalCiphertext values) {
			encodeElGamalComputationsValues(values);
			encodeBigIntegers();
			return Base64.getEncoder().encodeToString(getBytes());
		}

		private void encodeBigInteger(final BigInteger value) {
			final byte[] bytes = value.toByteArray();
			bigIntegerBuffers.add(encodeInt(bytes.length));
			bigIntegerBuffers.add(ByteBuffer.wrap(bytes));
		}

		private void encodeBigIntegerIndex(final BigInteger value) {
			final Integer index = bigIntegers.computeIfAbsent(value, v -> bigIntegers.size());
			valuesBuffers.add(encodeInt(index));
		}

		private void encodeBigIntegers() {
			bigIntegerBuffers.add(encodeInt(bigIntegers.size()));
			bigIntegers.keySet().forEach(this::encodeBigInteger);
		}

		private void encodeElGamalComputationsValues(final ElGamalCiphertext values) {
			final ZpGroupElement gamma = values.getGamma();
			final List<ZpGroupElement> phis = values.getPhis();
			encodeSize(phis.size() + 1);
			encodeZpGroupElement(gamma);
			phis.forEach(this::encodeZpGroupElement);
		}

		private ByteBuffer encodeInt(final int value) {
			return (ByteBuffer) ByteBuffer.allocate(Integer.BYTES).putInt(value).flip();
		}

		private void encodeSize(final int size) {
			valuesBuffers.add(encodeInt(size));
		}

		private void encodeZpGroupElement(final ZpGroupElement element) {
			encodeBigIntegerIndex(element.getP());
			encodeBigIntegerIndex(element.getQ());
			encodeBigIntegerIndex(element.getValue());
		}

		private Stream<ByteBuffer> getBufferStream() {
			return Stream.concat(bigIntegerBuffers.stream(), valuesBuffers.stream());
		}

		private byte[] getBytes() {
			final int length = getBufferStream().mapToInt(Buffer::remaining).sum();
			final ByteBuffer bytes = ByteBuffer.allocate(length);
			getBufferStream().forEach(bytes::put);
			return bytes.array();
		}
	}
}
