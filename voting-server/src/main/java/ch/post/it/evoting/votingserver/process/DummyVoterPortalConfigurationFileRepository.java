/*
 * (c) Copyright 2026 Swiss Post Ltd.
 */
package ch.post.it.evoting.votingserver.process;

import static com.google.common.base.Preconditions.checkNotNull;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;

import org.springframework.stereotype.Repository;

import tools.jackson.databind.json.JsonMapper;

@Repository
public class DummyVoterPortalConfigurationFileRepository {

	private static final String DUMMY_FILE_NAME = "/dummy-voter-portal-configuration.json";

	private final JsonMapper jsonMapper;

	public DummyVoterPortalConfigurationFileRepository(final JsonMapper jsonMapper) {
		this.jsonMapper = jsonMapper;
	}

	public VoterPortalConfiguration getDummyVoterPortalConfiguration() {
		try (final InputStream resourceAsStream = this.getClass().getResourceAsStream(DUMMY_FILE_NAME)) {
			checkNotNull(resourceAsStream);
			final BufferedReader in = new BufferedReader(new InputStreamReader(resourceAsStream, StandardCharsets.UTF_8));
			return jsonMapper.readValue(in, VoterPortalConfiguration.class);
		} catch (final IOException e) {
			throw new UncheckedIOException("Unable to read the dummy voter portal config payload file.", e);
		}
	}
}
