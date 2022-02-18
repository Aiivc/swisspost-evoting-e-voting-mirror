/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.backoffice.election.information.authority.service;

import java.util.List;

import ch.post.it.evoting.backoffice.election.information.commons.bean.MixDecKeysResponse;

/**
 * The Interface MixDecryptKeysService.
 */
public interface MixDecryptKeysService {

	/**
	 * Request the MixDec Public Keys to the Online Voting Channel.
	 *
	 * @param electionEventId      the election event id
	 * @param electoralAuthorities the electoral authorities related
	 * @return the MixDec key response
	 */
	MixDecKeysResponse requestMixDecryptKeys(final String electionEventId, final List<String> electoralAuthorities);

}
