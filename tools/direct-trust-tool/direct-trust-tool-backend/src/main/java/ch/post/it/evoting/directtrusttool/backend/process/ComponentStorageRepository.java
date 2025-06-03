/*
 * (c) Copyright 2025 Swiss Post Ltd.
 */
package ch.post.it.evoting.directtrusttool.backend.process;

import static ch.post.it.evoting.cryptoprimitives.collection.ImmutableSet.toImmutableSet;
import static ch.post.it.evoting.directtrusttool.backend.process.session.SessionIdValidator.validateSessionId;
import static com.google.common.base.Preconditions.checkArgument;
import static com.google.common.base.Preconditions.checkNotNull;
import static com.google.common.base.Preconditions.checkState;

import java.nio.ByteBuffer;
import java.nio.CharBuffer;
import java.nio.charset.StandardCharsets;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

import org.springframework.stereotype.Repository;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;

import ch.post.it.evoting.cryptoprimitives.collection.ImmutableByteArray;
import ch.post.it.evoting.cryptoprimitives.collection.ImmutableSet;
import ch.post.it.evoting.evotinglibraries.domain.signature.Alias;

@Repository
public class ComponentStorageRepository {
	private static final String PROPERTY_FILE = "session.properties";
	private final FileRepository fileRepository;
	private final ObjectMapper mapper;

	public ComponentStorageRepository(final FileRepository fileRepository) {
		this.fileRepository = fileRepository;
		this.mapper = new ObjectMapper();
	}

	public void createNewStorage(final String sessionId, final ImmutableSet<Alias> wantedComponents) {
		validateSessionId(sessionId);
		checkNotNull(wantedComponents);
		checkArgument(!wantedComponents.isEmpty());

		final Path sessionDirectory = Path.of(sessionId);
		Arrays.stream(Alias.values()).forEach(component -> fileRepository.createDirectory(sessionDirectory.resolve(component.name())));
		putGlobalStorageKey(sessionId, "selected_component", wantedComponents.stream().map(Alias::get).collect(Collectors.joining(",")));
	}

	public void deleteStorage(final String sessionId) {
		validateSessionId(sessionId);
		final Path sessionDirectory = Path.of(sessionId);
		fileRepository.removeDirectory(sessionDirectory);
	}

	public void putGlobalStorageKey(final String sessionId, final String key, final String value) {
		validateSessionId(sessionId);
		checkNotNull(key);
		checkNotNull(value);

		final Map<String, String> map = readGlobalMap(sessionId);
		map.put(key, value);
		writeGlobalMap(sessionId, map);
	}

	public String getGlobalStorageKey(final String sessionId, final String key) {
		validateSessionId(sessionId);
		checkNotNull(key);
		checkState(key.matches("^\\w+$"), "The key must only contain letters, numbers and underscore.");
		return readGlobalMap(sessionId).get(key);
	}

	public String getGlobalStorageKey(final String sessionId, final String key, final String defaultValue) {
		checkNotNull(defaultValue);

		return Optional.ofNullable(readGlobalMap(sessionId).get(key))
				.orElse(defaultValue);
	}

	private Map<String, String> readGlobalMap(final String sessionId) {
		final Path propertyFile = Path.of(sessionId).resolve(PROPERTY_FILE);

		return fileRepository.readFile(propertyFile)
				.map(ImmutableByteArray::elements)
				.map(bytes -> new String(bytes, StandardCharsets.UTF_8))
				.map(s -> {
					try {
						return mapper.readValue(s, new TypeReference<HashMap<String, String>>() {
						});
					} catch (final JsonProcessingException e) {
						throw new ComponentStorageRepositoryException(e);
					}
				})
				.orElse(new HashMap<>());
	}

	private void writeGlobalMap(final String sessionId, final Map<String, String> map) {
		final Path propertyFile = Path.of(sessionId).resolve(PROPERTY_FILE);
		try {
			fileRepository.writeFile(propertyFile, new ImmutableByteArray(mapper.writeValueAsBytes(map)));
		} catch (final JsonProcessingException e) {
			throw new ComponentStorageRepositoryException(e);
		}
	}

	public ImmutableSet<Alias> selectedComponents(final String sessionId) {
		validateSessionId(sessionId);
		return Arrays.stream(getGlobalStorageKey(sessionId, "selected_component", "").split(","))
				.filter(s -> !s.isBlank())
				.map(Alias::getByComponentName)
				.collect(toImmutableSet());
	}

	public Optional<char[]> getCharArray(final Key key) {
		return getBytes(key)
				.map(ImmutableByteArray::elements)
				.map(ByteBuffer::wrap)
				.map(StandardCharsets.UTF_8::decode)
				.map(charBuffer -> Arrays.copyOfRange(charBuffer.array(), charBuffer.arrayOffset(), charBuffer.limit()));
	}

	public Optional<ImmutableByteArray> getBytes(final Key key) {
		return fileRepository.readFile(getKeyLocation(key));
	}

	public void putCharArray(final Key key, final char[] value) {
		final ByteBuffer byteBuffer = StandardCharsets.UTF_8.encode(CharBuffer.wrap(value));
		putBytes(key, new ImmutableByteArray(Arrays.copyOfRange(byteBuffer.array(), byteBuffer.arrayOffset(), byteBuffer.limit())));
	}

	public void putBytes(final Key key, final ImmutableByteArray value) {
		fileRepository.writeFile(getKeyLocation(key), value);
	}

	private Path getKeyLocation(final Key key) {
		return Path.of(key.sessionId).resolve(key.component.name()).resolve(key.type.getKeyLabel());
	}

	public enum Type {
		KEYSTORE("keystore", "keystore", "p12"),
		PUBLIC_KEY("public-key", "certificate", "pem"),
		PASSWORD("password", "pw", "txt");

		private final String keyLabel;
		private final String fileNameId;
		private final String extension;

		Type(final String keyLabel, final String fileNameId, final String extension) {
			this.keyLabel = keyLabel;
			this.fileNameId = fileNameId;
			this.extension = extension;
		}

		public String getKeyLabel() {
			return keyLabel;
		}

		public String getFileNameId() {
			return fileNameId;
		}

		public String getExtension() {
			return extension;
		}
	}

	public record Key(String sessionId, Alias component, Type type) {
		public Key {
			validateSessionId(sessionId);
			checkNotNull(component);
			checkNotNull(type);
		}
	}

	public static class ComponentStorageRepositoryException extends RuntimeException {
		public ComponentStorageRepositoryException(final Throwable cause) {
			super(cause);
		}
	}
}
