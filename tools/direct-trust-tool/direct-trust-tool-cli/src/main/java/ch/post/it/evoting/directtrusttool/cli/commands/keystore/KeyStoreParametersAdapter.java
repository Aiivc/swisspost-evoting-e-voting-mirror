/*
 * (c) Copyright 2024 Swiss Post Ltd.
 */
package ch.post.it.evoting.directtrusttool.cli.commands.keystore;

import static java.lang.Integer.parseInt;

import java.nio.file.Paths;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

import org.springframework.stereotype.Service;

import ch.post.it.evoting.cryptoprimitives.signing.AuthorityInformation;
import ch.post.it.evoting.directtrusttool.cli.CommandParameter;
import ch.post.it.evoting.directtrusttool.cli.Parameters;

/**
 * Map the internal generic parameters object to a dedicated pojo.
 */
@Service
public final class KeyStoreParametersAdapter {

	/**
	 * Processes {@code receivedParameters} returns an adapted version of the parameters, encapsulated within a {@link KeyStoreParametersContainer}.
	 *
	 * @param receivedParameters the parameters to adapt.
	 * @return the adapted parameters.
	 */
	public KeyStoreParametersContainer adapt(final Parameters receivedParameters) {
		AuthorityInformation authorityInformation = AuthorityInformation.builder()
				.setCommonName(receivedParameters.getParam(CommandParameter.CERTIFICATE_COMMON_NAME.getParameterName()))
				.setCountry(receivedParameters.getParam(CommandParameter.CERTIFICATE_COUNTRY.getParameterName()))
				.setState(receivedParameters.getParam(CommandParameter.CERTIFICATE_STATE.getParameterName()))
				.setLocality(receivedParameters.getParam(CommandParameter.CERTIFICATE_LOCALITY.getParameterName()))
				.setOrganisation(receivedParameters.getParam(CommandParameter.CERTIFICATE_ORGANISATION.getParameterName()))
				.build();

		return KeyStoreParametersContainer.builder()
				.setAlias(receivedParameters.getParam(CommandParameter.ALIAS.getParameterName()))
				.setOutputPath(Paths.get(receivedParameters.getParam(CommandParameter.OUT.getParameterName())))
				.setValidFrom(stringToDate(receivedParameters.getParam(CommandParameter.VALID_FROM.getParameterName())))
				.setValidUntil(stringToDate(receivedParameters.getParam(CommandParameter.VALID_UNTIL.getParameterName())))
				.setAuthorityInformation(authorityInformation)
				.setPasswordLength(parseInt(receivedParameters.getParam(CommandParameter.PASSWORD_LENGTH.getParameterName())))
				.build();
	}

	private LocalDate stringToDate(final String date) {
		final String pattern = "dd/MM/yyyy";
		return LocalDate.parse(date, DateTimeFormatter.ofPattern(pattern));
	}
}