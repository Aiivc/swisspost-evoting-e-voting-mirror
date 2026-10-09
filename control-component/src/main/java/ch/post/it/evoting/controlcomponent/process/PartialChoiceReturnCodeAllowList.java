/*
 * (c) Copyright 2026 Swiss Post Ltd.
 */
package ch.post.it.evoting.controlcomponent.process;

public interface PartialChoiceReturnCodeAllowList {

	boolean exists(final String longVoteCastReturnCode);
}
