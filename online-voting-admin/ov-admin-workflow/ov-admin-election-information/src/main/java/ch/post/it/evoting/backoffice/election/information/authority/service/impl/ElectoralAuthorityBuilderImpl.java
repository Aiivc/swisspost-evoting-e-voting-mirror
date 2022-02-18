/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.backoffice.election.information.authority.service.impl;

import java.util.Date;
import java.util.List;

import ch.post.it.evoting.backoffice.election.information.authority.service.AuthorityBuilder;
import ch.post.it.evoting.backoffice.election.information.authority.service.bean.BoardMember;
import ch.post.it.evoting.backoffice.election.information.authority.service.bean.CreateUpdateElectoralAuthorityRequest;
import ch.post.it.evoting.backoffice.election.information.authority.service.exception.ElectoralAuthorityException;
import ch.post.it.evoting.backoffice.election.information.commons.logging.LogUtil;
import ch.post.it.evoting.backoffice.election.information.model.entity.ElectionEvent;
import ch.post.it.evoting.backoffice.election.information.model.entity.ElectoralAuthority;
import ch.post.it.evoting.backoffice.election.information.model.entity.ElectoralBoardMember;
import ch.post.it.evoting.backoffice.election.information.model.entity.PrimaryKeyGenerator;
import ch.post.it.evoting.backoffice.election.information.model.entity.Status;

/**
 * The Class ElectoralAuthorityBuilderImpl.
 */
public class ElectoralAuthorityBuilderImpl implements AuthorityBuilder {

	/**
	 * The title.
	 */
	private final String title;
	/**
	 * The status.
	 */
	private final Status status;
	/**
	 * The minimum threshold.
	 */
	private final String minimumThreshold;
	/**
	 * The election event.
	 */
	private final ElectionEvent electionEvent;
	/**
	 * The board members.
	 */
	private final List<BoardMember> boardMembers;
	/**
	 * The description.
	 */
	private String description;
	/**
	 * The alias.
	 */
	private String alias;
	/**
	 * The electoral authority.
	 */
	private ElectoralAuthority electoralAuthority;

	/**
	 * Instantiates a new electoral authority builder impl.
	 *
	 * @param requestData   the request data
	 * @param electionEvent the election event
	 */
	public ElectoralAuthorityBuilderImpl(final CreateUpdateElectoralAuthorityRequest requestData, final ElectionEvent electionEvent) {
		title = requestData.getTitle();
		description = requestData.getDescription();
		alias = requestData.getAlias();
		boardMembers = requestData.getElectoralBoardMembers();
		status = Status.NEW;
		minimumThreshold = requestData.getMinimumThreshold();
		this.electionEvent = electionEvent;
	}

	/**
	 * Instantiates a new electoral authority builder impl.
	 *
	 * @param electoralAuthority the electoral authority
	 * @param requestData        the request data
	 * @param electionEvent      the election event
	 */
	public ElectoralAuthorityBuilderImpl(final ElectoralAuthority electoralAuthority, final CreateUpdateElectoralAuthorityRequest requestData,
			final ElectionEvent electionEvent) {

		if (requestData == null) {
			throw new ElectoralAuthorityException("Electoral Authority is null");
		}

		title = requestData.getTitle();
		description = requestData.getDescription();
		alias = requestData.getAlias();
		status = Status.NEW;
		minimumThreshold = requestData.getMinimumThreshold();
		boardMembers = requestData.getElectoralBoardMembers();
		this.electoralAuthority = electoralAuthority;
		this.electionEvent = electionEvent;
	}

	/**
	 * Builds the electoral authority.
	 *
	 * @return the electoral authority
	 * @see AuthorityBuilder#build()
	 */
	@Override
	public ElectoralAuthority build() {

		validateFields();
		validateElectoralMembers();

		final Date now = new Date();

		if (electoralAuthority == null) {
			electoralAuthority = new ElectoralAuthority();
			electoralAuthority.setId(PrimaryKeyGenerator.generate());
			electoralAuthority.setCreated(now);
		}

		electoralAuthority.setTitle(title.trim());
		electoralAuthority.setAlias(alias);
		electoralAuthority.setDescription(description);
		electoralAuthority.setElectionEvent(electionEvent);
		electoralAuthority.setLastModified(now);
		electoralAuthority.setStatus(status);
		electoralAuthority.setMinimumThreshold(Integer.parseInt(minimumThreshold));

		buildMembersList();

		return electoralAuthority;
	}

	/**
	 * Validate fields.
	 */
	private void validateFields() {

		if (electionEvent == null) {
			LogUtil.error("Election Event is null");
			throw new ElectoralAuthorityException("Election Event is null");
		}

		if (title == null || title.isEmpty()) {
			LogUtil.error("Title must not be null in Electoral Authority");
			throw new ElectoralAuthorityException("Title must not be null in Electoral Authority");
		}

		if (alias != null) {
			alias = alias.trim();
		}

		if (description != null) {
			description = description.trim();
		}

		checkMinimumThreshold();
	}

	/**
	 * Check minumum threshold.
	 */
	private void checkMinimumThreshold() {
		if (minimumThreshold == null) {
			LogUtil.error("Minimum Threshold of Electoral Board cannot be empty");
			throw new ElectoralAuthorityException("Minimum Threshold of Electoral Board cannot be empty");
		}
	}

	/**
	 * Builds the members list.
	 */
	private void buildMembersList() {
		electoralAuthority.getElectoralBoardMembers().clear();
		for (final BoardMember boardMember : boardMembers) {
			final ElectoralBoardMember electoralBoardMember = new ElectoralBoardMember();
			electoralBoardMember.setId(PrimaryKeyGenerator.generate());
			electoralBoardMember.setName(boardMember.getMemberName());
			electoralBoardMember.setOrder(boardMember.getOrder());
			electoralAuthority.getElectoralBoardMembers().add(electoralBoardMember);
		}
	}

	/**
	 * Validate electoral members.
	 */
	private void validateElectoralMembers() {
		if (boardMembers == null) {
			LogUtil.error("Board Members is null");
			throw new ElectoralAuthorityException("Board Members is null");
		}
	}
}
