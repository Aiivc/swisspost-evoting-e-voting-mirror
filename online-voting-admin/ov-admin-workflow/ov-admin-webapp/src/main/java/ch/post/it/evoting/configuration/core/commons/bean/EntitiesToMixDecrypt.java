/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.configuration.core.commons.bean;

import java.util.ArrayList;
import java.util.List;

public class EntitiesToMixDecrypt {

	private final List<String> idsToMixDecrypt = new ArrayList<String>();

	private boolean ignoreNotReady;

	private boolean ignoreNotFound;

	public List<String> getIdsToMixDecrypt() {
		return idsToMixDecrypt;
	}

	public boolean isIgnoreNotReady() {
		return ignoreNotReady;
	}

	public void setIgnoreNotReady(final boolean ignoreNotReady) {
		this.ignoreNotReady = ignoreNotReady;
	}

	public boolean isIgnoreNotFound() {
		return ignoreNotFound;
	}

	public void setIgnoreNotFound(final boolean ignoreNotFound) {
		this.ignoreNotFound = ignoreNotFound;
	}

}
