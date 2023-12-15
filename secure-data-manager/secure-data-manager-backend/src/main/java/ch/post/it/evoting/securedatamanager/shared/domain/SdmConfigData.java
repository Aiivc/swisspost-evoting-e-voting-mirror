/*
 * (c) Copyright 2023 Swiss Post Ltd.
 */
package ch.post.it.evoting.securedatamanager.shared.domain;

import java.util.HashMap;
import java.util.Map;

public class SdmConfigData {

	Map<String, Object> config = new HashMap<>();

	public Map<String, Object> getConfig() {
		return config;
	}

	public void setConfig(final Map<String, Object> config) {
		this.config = config;
	}

}
