/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.backoffice.election.information.authority.service.bean;

import java.util.ArrayList;
import java.util.List;

import com.fasterxml.jackson.annotation.JsonProperty;

/**
 * The Class CreateUpdateAdministrationAuthorityRequest.
 */
public class CreateUpdateAdministrationAuthorityRequest {
	/**
	 * The title.
	 */
	@JsonProperty("title")
	private String title;

	/**
	 * The alias.
	 */
	@JsonProperty("alias")
	private String alias;

	/**
	 * The description.
	 */
	@JsonProperty("description")
	private String description;

	/**
	 * The minimum threshold.
	 */
	@JsonProperty("minimumThreshold")
	private String minimumThreshold;

	/**
	 * The electoral board members.
	 */
	@JsonProperty("administrationBoardMembers")
	private List<BoardMember> administrationBoardMembers = new ArrayList<BoardMember>();

	/**
	 * The bound election event ids.
	 */
	@JsonProperty("boundElectionEventIds")
	private List<String> boundElectionEventIds = new ArrayList<String>();

	/**
	 * The mode.
	 */
	private String mode = "create";

	/**
	 * The tenant id.
	 */
	private String tenantId;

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
	public String getMinimumThreshold() {
		return minimumThreshold;
	}

	/**
	 * Sets the minimum threshold.
	 *
	 * @param minimumThreshold The minimumThreshold to set.
	 */
	public void setMinimumThreshold(final String minimumThreshold) {
		this.minimumThreshold = minimumThreshold;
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
	 * Sets the administration board members.
	 *
	 * @param administrationBoardMembers The administrationBoardMembers to set.
	 */
	public void setAdministrationBoardMembers(final List<BoardMember> administrationBoardMembers) {
		this.administrationBoardMembers = administrationBoardMembers;
	}

	/**
	 * Gets the bound election event ids.
	 *
	 * @return Returns the boundElectionEventIds.
	 */
	public List<String> getBoundElectionEventIds() {
		return boundElectionEventIds;
	}

	/**
	 * Sets the bound election event ids.
	 *
	 * @param boundElectionEventIds The boundElectionEventIds to set.
	 */
	public void setBoundElectionEventIds(final List<String> boundElectionEventIds) {
		this.boundElectionEventIds = boundElectionEventIds;
	}

	/**
	 * Gets the mode.
	 *
	 * @return Returns the mode.
	 */
	public String getMode() {
		return mode;
	}

	/**
	 * Sets the mode.
	 *
	 * @param mode The mode to set.
	 */
	public void setMode(final String mode) {
		this.mode = mode;
	}

	/**
	 * Gets the tenant id.
	 *
	 * @return Returns the tenantId.
	 */
	public String getTenantId() {
		return tenantId;
	}

	/**
	 * Sets the Tenant ID.
	 *
	 * @param tenantId
	 */
	public void setTenantId(final String tenantId) {
		this.tenantId = tenantId;
	}
}
