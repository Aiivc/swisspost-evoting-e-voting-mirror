/*
 * (c) Copyright 2021 Swiss Post Ltd.
 */
package ch.post.it.evoting.backoffice.election.information.commons.util;

import java.io.IOException;
import java.util.Arrays;
import java.util.List;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;

import ch.post.it.evoting.backoffice.election.information.commons.logging.LogUtil;
import ch.post.it.evoting.cryptolib.api.exceptions.CryptoLibException;

public class StringMatrixTransformUtil {

	private StringMatrixTransformUtil() {
	}

	public static List<List<String>> fromStringToMatrix(final String fusions) {
		if (fusions == null || fusions.isEmpty()) {
			return Arrays.asList(Arrays.asList());
		}

		ObjectMapper mapper = new ObjectMapper();
		try {
			return mapper.readValue(fusions, new TypeReference<List<List<String>>>() {
			});
		} catch (IOException e) {
			LogUtil.error("Fusions field was not transformed from String: " + fusions + ". IOException: " + e.getMessage());
			throw new CryptoLibException("Error trying to transform from String to Matrix.", e);
		}
	}

	public static String fromMatrixToString(final List<List<String>> fusions, final String questionId) {
		ObjectMapper mapper = new ObjectMapper();
		try {
			String json = mapper.writeValueAsString(fusions);
			return json;

		} catch (JsonProcessingException e) {
			LogUtil.error("Fusion was not set for question id=" + questionId + ". JsonProcessingException: " + e.getMessage());
			throw new CryptoLibException("Error trying to transform from Matrix to String.", e);
		}
	}
}
