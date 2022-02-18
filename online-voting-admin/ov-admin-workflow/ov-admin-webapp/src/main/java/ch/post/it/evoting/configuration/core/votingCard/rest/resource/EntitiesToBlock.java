/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.configuration.core.votingCard.rest.resource;

import java.util.ArrayList;
import java.util.List;

/**
 * The Class EntitiesToBlock.
 */
public class EntitiesToBlock {

	/**
	 * The ids to block.
	 */
	private List<String> idsToBlock = new ArrayList<String>();

	/**
	 * Gets the ids to block.
	 *
	 * @return Returns the idsToBlock.
	 */
	public List<String> getIdsToBlock() {
		return idsToBlock;
	}

	/**
	 * Sets the ids to block.
	 *
	 * @param idsToBlock The idsToBlock to set.
	 */
	public void setIdsToBlock(final List<String> idsToBlock) {
		this.idsToBlock = idsToBlock;
	}
}
