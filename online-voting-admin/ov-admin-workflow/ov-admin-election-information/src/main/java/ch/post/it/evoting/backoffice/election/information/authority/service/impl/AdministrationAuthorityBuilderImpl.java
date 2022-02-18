/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.backoffice.election.information.authority.service.impl;

import java.util.Date;
import java.util.List;

import ch.post.it.evoting.backoffice.election.information.authority.service.AuthorityBuilder;
import ch.post.it.evoting.backoffice.election.information.authority.service.bean.BoardMember;
import ch.post.it.evoting.backoffice.election.information.authority.service.bean.CreateUpdateAdministrationAuthorityRequest;
import ch.post.it.evoting.backoffice.election.information.authority.service.exception.AdministrationAuthorityException;
import ch.post.it.evoting.backoffice.election.information.commons.logging.LogUtil;
import ch.post.it.evoting.backoffice.election.information.model.entity.AdministrationAuthority;
import ch.post.it.evoting.backoffice.election.information.model.entity.AdministrationBoardMember;
import ch.post.it.evoting.backoffice.election.information.model.entity.PrimaryKeyGenerator;
import ch.post.it.evoting.backoffice.election.information.model.entity.Status;
import ch.post.it.evoting.backoffice.election.information.model.entity.Tenant;

/**
 * The Class AdministrationAuthorityBuilderImpl.
 */
public class AdministrationAuthorityBuilderImpl implements AuthorityBuilder {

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
	 * The board members.
	 */
	private final List<BoardMember> boardMembers;
	/**
	 * The tenant.
	 */
	private final Tenant tenant;
	/**
	 * The description.
	 */
	private String description;
	/**
	 * The alias.
	 */
	private String alias;
	/**
	 * The administration authority.
	 */
	private AdministrationAuthority administrationAuthority;

	/**
	 * Instantiates a new administration authority builder impl.
	 *
	 * @param requestData the request data
	 * @param tenant      the tenant
	 */
	public AdministrationAuthorityBuilderImpl(final CreateUpdateAdministrationAuthorityRequest requestData, final Tenant tenant) {
		title = requestData.getTitle();
		description = requestData.getDescription();
		alias = requestData.getAlias();
		boardMembers = requestData.getAdministrationBoardMembers();
		status = Status.NEW;
		minimumThreshold = requestData.getMinimumThreshold();
		this.tenant = tenant;
	}

	/**
	 * Instantiates a new administration authority builder impl.
	 *
	 * @param administrationAuthority the administration authority
	 * @param requestData             the request data
	 * @param tenant                  the tenant
	 */
	public AdministrationAuthorityBuilderImpl(final AdministrationAuthority administrationAuthority,
			final CreateUpdateAdministrationAuthorityRequest requestData, final Tenant tenant) {

		if (requestData == null) {
			throw new AdministrationAuthorityException("Administration Authority is null");
		}

		title = requestData.getTitle();
		description = requestData.getDescription();
		alias = requestData.getAlias();
		status = Status.NEW;
		minimumThreshold = requestData.getMinimumThreshold();
		boardMembers = requestData.getAdministrationBoardMembers();
		this.administrationAuthority = administrationAuthority;
		this.tenant = tenant;
	}

	/**
	 * Builds the administration authority.
	 *
	 * @return the administration authority
	 * @see AuthorityBuilder#build()
	 */
	@Override
	public AdministrationAuthority build() {

		validateFields();
		validateAdministrationMembers();

		final Date now = new Date();

		if (administrationAuthority == null) {
			administrationAuthority = new AdministrationAuthority();
			administrationAuthority.setId(PrimaryKeyGenerator.generate());
			administrationAuthority.setCreated(now);
		}

		administrationAuthority.setTitle(title.trim());
		administrationAuthority.setAlias(alias);
		administrationAuthority.setDescription(description);
		administrationAuthority.setLastModified(now);
		administrationAuthority.setStatus(status);
		administrationAuthority.setMinimumThreshold(Integer.parseInt(minimumThreshold));
		administrationAuthority.setTenant(tenant);

		buildMembersList();

		return administrationAuthority;
	}

	/**
	 * Validate fields.
	 */
	private void validateFields() {

		if (title == null || title.isEmpty()) {
			LogUtil.error("Title must not be null in Administration Authority");
			throw new AdministrationAuthorityException("Title must not be null in Administration Authority");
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
			LogUtil.error("Minimum Threshold of Administration Board cannot be empty");
			throw new AdministrationAuthorityException("Minimum Threshold of Administration Board cannot be empty");
		}
	}

	/**
	 * Builds the members list.
	 */
	private void buildMembersList() {
		administrationAuthority.getAdministrationBoardMembers().clear();
		for (final BoardMember boardMember : boardMembers) {
			final AdministrationBoardMember administrationBoardMember = new AdministrationBoardMember();
			administrationBoardMember.setId(PrimaryKeyGenerator.generate());
			administrationBoardMember.setName(boardMember.getMemberName());
			administrationBoardMember.setOrder(boardMember.getOrder());
			administrationAuthority.getAdministrationBoardMembers().add(administrationBoardMember);
		}
	}

	/**
	 * Validate administration members.
	 */
	private void validateAdministrationMembers() {
		if (boardMembers == null) {
			LogUtil.error("Board Members is null");
			throw new AdministrationAuthorityException("Board Members is null");
		}
	}
}
