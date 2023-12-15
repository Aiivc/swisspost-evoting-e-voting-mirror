/*
 * (c) Copyright 2023 Swiss Post Ltd.
 */
package ch.post.it.evoting.securedatamanager.tally.domain;

public class IdleState {

	private boolean idle;

	public IdleState() {
		this.idle = false;
	}

	public boolean isIdle() {
		return idle;
	}

	public void setIdle(final boolean idle) {
		this.idle = idle;
	}
}
