/*
 * (c) Copyright 2024 Swiss Post Ltd.
 */
package ch.post.it.evoting.directtrusttool.cli.commands.keystore;

import static ch.post.it.evoting.directtrusttool.cli.commands.keystore.ParametersMapGenerator.ALIAS_VALUE;
import static ch.post.it.evoting.directtrusttool.cli.commands.keystore.ParametersMapGenerator.CERTIFICATE_COMMON_NAME_VALUE;
import static ch.post.it.evoting.directtrusttool.cli.commands.keystore.ParametersMapGenerator.CERTIFICATE_COUNTRY_VALUE;
import static ch.post.it.evoting.directtrusttool.cli.commands.keystore.ParametersMapGenerator.CERTIFICATE_LOCALITY_VALUE;
import static ch.post.it.evoting.directtrusttool.cli.commands.keystore.ParametersMapGenerator.CERTIFICATE_ORGANISATION_VALUE;
import static ch.post.it.evoting.directtrusttool.cli.commands.keystore.ParametersMapGenerator.CERTIFICATE_STATE_VALUE;
import static ch.post.it.evoting.directtrusttool.cli.commands.keystore.ParametersMapGenerator.OUT_VALUE;
import static ch.post.it.evoting.directtrusttool.cli.commands.keystore.ParametersMapGenerator.PASSWORD_LENGTH_VALUE;
import static ch.post.it.evoting.directtrusttool.cli.commands.keystore.ParametersMapGenerator.VALID_FROM_VALUE;
import static ch.post.it.evoting.directtrusttool.cli.commands.keystore.ParametersMapGenerator.VALID_UNTIL_VALUE;
import static ch.post.it.evoting.directtrusttool.cli.commands.keystore.ParametersMapGenerator.getMapWithAllParameter;
import static ch.post.it.evoting.directtrusttool.cli.commands.keystore.ParametersMapGenerator.getMapWithMandatoryParameter;
import static ch.post.it.evoting.directtrusttool.cli.commands.keystore.ParametersMapGenerator.mapToParameters;
import static java.lang.Integer.parseInt;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.nio.file.Paths;
import java.time.format.DateTimeFormatter;
import java.util.Map;
import java.util.stream.Stream;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

import com.google.common.base.Throwables;

import ch.post.it.evoting.cryptoprimitives.signing.AuthorityInformation;
import ch.post.it.evoting.directtrusttool.cli.Parameters;

class KeyStoreParametersAdapterTest {

	final KeyStoreParametersAdapter adapter = new KeyStoreParametersAdapter();
	final DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd/MM/yyyy");

	@Test
	void provideAllValidParameters_holderCreatedWithoutIssue() {
		// given
		final Parameters currentParameter = mapToParameters(getMapWithAllParameter());

		// when
		final KeyStoreParametersContainer holder = adapter.adapt(currentParameter);
		final AuthorityInformation info = holder.getAuthorityInformation();

		// then
		assertEquals(ALIAS_VALUE, holder.getAlias());
		assertEquals(Paths.get(OUT_VALUE), holder.getOutputPath());
		assertEquals(parseInt(PASSWORD_LENGTH_VALUE), holder.getPasswordLength());
		assertEquals(VALID_FROM_VALUE, holder.getValidFrom().format(formatter));
		assertEquals(VALID_UNTIL_VALUE, holder.getValidUntil().format(formatter));

		assertEquals(CERTIFICATE_COMMON_NAME_VALUE, info.getCommonName());
		assertEquals(CERTIFICATE_STATE_VALUE, info.getState());
		assertEquals(CERTIFICATE_COUNTRY_VALUE, info.getCountry());
		assertEquals(CERTIFICATE_ORGANISATION_VALUE, info.getOrganisation());
		assertEquals(CERTIFICATE_LOCALITY_VALUE, info.getLocality());
	}

	@ParameterizedTest(name = "{0} is expected to be invalid.")
	@MethodSource("invalidParametersProvider")
	void provideOneMissingParameter_holderThrowAnException(final String missingParameterName, final Map<String, String> parameters) {
		final Parameters currentParameter = mapToParameters(parameters);

		final IllegalArgumentException illegalArgumentException = assertThrows(IllegalArgumentException.class, () -> adapter.adapt(currentParameter));
		assertTrue(Throwables.getRootCause(illegalArgumentException).getMessage().contains(missingParameterName));
	}

	static Stream<Arguments> invalidParametersProvider() {
		return getMapWithMandatoryParameter().keySet().stream()
				.map(s -> {
					final Map<String, String> map = getMapWithAllParameter();
					map.remove(s);
					return Arguments.of(s, map);
				});
	}
}
