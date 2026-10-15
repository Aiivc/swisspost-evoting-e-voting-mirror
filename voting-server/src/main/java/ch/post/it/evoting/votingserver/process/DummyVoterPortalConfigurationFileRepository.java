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

import tools.jackson.databind.JsonNode;
import tools.jackson.databind.json.JsonMapper;

import ch.post.it.evoting.cryptoprimitives.collection.ImmutableByteArray;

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
			final JsonNode dummy = jsonMapper.readTree(in);

			final VoterPortalConfiguration voterPortalConfiguration = new VoterPortalConfiguration(
					checkNotNull(dummy.get("electionEventId")).asString());
			voterPortalConfiguration.setConfig(ImmutableByteArray.of(jsonMapper.writeValueAsBytes(checkNotNull(dummy.get("config")))));
			voterPortalConfiguration.setFavicon(jsonMapper.treeToValue(checkNotNull(dummy.get("favicon")), ImmutableByteArray.class));
			voterPortalConfiguration.setLogo(jsonMapper.treeToValue(checkNotNull(dummy.get("logo")), ImmutableByteArray.class));
			return voterPortalConfiguration;
		} catch (final IOException e) {
			throw new UncheckedIOException("Unable to read the dummy voter portal config payload file.", e);
		}
	}
}
