/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.configuration.core.authority.rest.resource;

import java.util.ArrayList;
import java.util.List;

import ch.post.it.evoting.backoffice.election.information.authority.service.bean.BoardMember;
import ch.post.it.evoting.configuration.core.election.event.rest.resource.ElectionEventResource;

/**
 * The Class AdministrationAuthorityResource.
 */
public class AdministrationAuthorityResource {

	/**
	 * The electoral board members.
	 */
	private final List<BoardMember> administrationBoardMembers = new ArrayList<BoardMember>();
	/**
	 * The resource id.
	 */
	private String resourceId;
	/**
	 * The tenant.
	 */
	private String tenant;
	/**
	 * The title.
	 */
	private String title;
	/**
	 * The alias.
	 */
	private String alias;
	/**
	 * The status.
	 */
	private String status;
	/**
	 * The description.
	 */
	private String description;
	/**
	 * The minimum threshold.
	 */
	private Integer minimumThreshold;
	/**
	 * The modification date.
	 */
	private String modificationDate;
	/**
	 * The bound election events.
	 */
	private List<ElectionEventResource> boundElectionEvents = new ArrayList<ElectionEventResource>();

	/**
	 * Gets the resource id.
	 *
	 * @return Returns the resourceId.
	 */
	public String getResourceId() {
		return resourceId;
	}

	/**
	 * Sets the resource id.
	 *
	 * @param resourceId The resourceId to set.
	 */
	public void setResourceId(final String resourceId) {
		this.resourceId = resourceId;
	}

	/**
	 * Gets the tenant.
	 *
	 * @return Returns the tenant.
	 */
	public String getTenant() {
		return tenant;
	}

	/**
	 * Sets the tenant.
	 *
	 * @param tenant The tenant to set.
	 */
	public void setTenant(final String tenant) {
		this.tenant = tenant;
	}

	/**
	 * Gets the alias.
	 *
	 * @return Returns the alias.
	 */
	public String getAlias() {
		return alias;
	}

	/**
	 * Sets the alias.
	 *
	 * @param alias The alias to set.
	 */
	public void setAlias(final String alias) {
		this.alias = alias;
	}

	/**
	 * Gets the status.
	 *
	 * @return Returns the status.
	 */
	public String getStatus() {
		return status;
	}

	/**
	 * Sets the status.
	 *
	 * @param status The status to set.
	 */
	public void setStatus(final String status) {
		this.status = status;
	}

	/**
	 * Gets the description.
	 *
	 * @return Returns the description.
	 */
	public String getDescription() {
		return description;
	}

	/**
	 * Sets the description.
	 *
	 * @param description The description to set.
	 */
	public void setDescription(final String description) {
		this.description = description;
	}

	/**
	 * Gets the minimum threshold.
	 *
	 * @return Returns the minimumThreshold.
	 */
	public Integer getMinimumThreshold() {
		return minimumThreshold;
	}

	/**
	 * Sets the minimum threshold.
	 *
	 * @param minimumThreshold The minimumThreshold to set.
	 */
	public void setMinimumThreshold(final Integer minimumThreshold) {
		this.minimumThreshold = minimumThreshold;
	}

	/**
	 * Gets the modification date.
	 *
	 * @return Returns the modificationDate.
	 */
	public String getModificationDate() {
		return modificationDate;
	}

	/**
	 * Sets the modification date.
	 *
	 * @param modificationDate The modificationDate to set.
	 */
	public void setModificationDate(final String modificationDate) {
		this.modificationDate = modificationDate;
	}

	/**
	 * Gets the administration board members.
	 *
	 * @return Returns the administrationBoardMembers.
	 */
	public List<BoardMember> getAdministrationBoardMembers() {
		return administrationBoardMembers;
	}

	/**
	 * Gets the title.
	 *
	 * @return Returns the title.
	 */
	public String getTitle() {
		return title;
	}

	/**
	 * Sets the title.
	 *
	 * @param title The title to set.
	 */
	public void setTitle(final String title) {
		this.title = title;
	}

	/**
	 * Gets the bound election events.
	 *
	 * @return Returns the boundElectionEvents.
	 */
	public List<ElectionEventResource> getBoundElectionEvents() {
		return boundElectionEvents;
	}

	/**
	 * Sets the bound election events.
	 *
	 * @param boundElectionEvents The boundElectionEvents to set.
	 */
	public void setBoundElectionEvents(final List<ElectionEventResource> boundElectionEvents) {
		this.boundElectionEvents = boundElectionEvents;
	}
}
