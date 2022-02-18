/*
/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.configuration.core.commons.application.properties;

import static com.google.common.base.Preconditions.checkNotNull;

import java.util.Collections;
import java.util.Map;
import java.util.WeakHashMap;

/**
 * The Class PropertiesLoader.
 */
public class PropertiesLoader {

	private static final Map<String, String> ENVIRONMENT_VARIABLE_CACHE = Collections.synchronizedMap(new WeakHashMap<>());

	private PropertiesLoader() {
		throw new IllegalStateException("Utility classes should not have public constructors");
	}

	/**
	 * Gets the property.
	 *
	 * @param name the name
	 * @return the property
	 */
	public static String getProperty(final String key) {
		//Standardise key format
		final String formatedKey = key.toUpperCase().replace(".", "_");
		return ENVIRONMENT_VARIABLE_CACHE.computeIfAbsent(formatedKey, PropertiesLoader::lookUpEnvironmentVariableAndCache);
	}

	private static String lookUpEnvironmentVariableAndCache(final String key) {
		final String value = System.getenv(key);
		checkNotNull(value, "Property was found neither in the cache nor as an environmental variable %s", key);
		ENVIRONMENT_VARIABLE_CACHE.put(key, value);
		return value;
	}
}
