/*
 * (c) Copyright 2021 Swiss Post Ltd.
 */
package ch.post.it.evoting.backoffice.election.information.model.entity;

import java.io.Serializable;
import java.util.Date;

import javax.persistence.Column;
import javax.persistence.Convert;
import javax.persistence.Entity;
import javax.persistence.Id;
import javax.persistence.Table;
import javax.persistence.Temporal;
import javax.persistence.TemporalType;
import javax.persistence.Transient;

import ch.post.it.evoting.backoffice.election.information.model.field.converter.ImportStatusConverter;
import ch.post.it.evoting.backoffice.election.information.model.field.converter.ImportTypeConverter;

/**
 * The Class Import.
 */
@Entity
@Table(name = "ovc_import")
public class Import implements Serializable {

	/**
	 * The Constant serialVersionUID.
	 */
	private static final long serialVersionUID = -2668043097895657372L;

	/**
	 * The Constant LEN_15.
	 */
	@Transient
	private static final int LEN_15 = 15;

	/**
	 * The Constant LEN_32.
	 */
	@Transient
	private static final int LEN_32 = 32;

	/**
	 * The Constant LEN_50.
	 */
	@Transient
	private static final int LEN_20 = 20;

	/**
	 * The Constant LEN_50.
	 */
	@Transient
	private static final int LEN_257 = 257;

	/**
	 * The id.
	 */
	@Id
	@Column(name = "id", length = LEN_32)
	private String id;

	/**
	 * The election event id.
	 */
	@Column(name = "election_event_ids", length = LEN_32)
	private String electionEventIds;

	/**
	 * The title.
	 */
	@Column(name = "name", nullable = false, length = LEN_257)
	private String name;

	/**
	 * The title.
	 */
	@Column(name = "content")
	private String content;

	/**
	 * The created.
	 */
	@Temporal(TemporalType.TIMESTAMP)
	@Column(name = "created_date", nullable = false, length = LEN_15)
	private Date created;

	/**
	 * The last modified.
	 */
	@Temporal(TemporalType.TIMESTAMP)
	@Column(name = "last_modified_date", nullable = false, length = LEN_15)
	private Date lastModified;

	/**
	 * The status.
	 */
	@Convert(converter = ImportStatusConverter.class)
	@Column(name = "status", nullable = false)
	private ImportStatus status;

	/**
	 * The type.
	 */
	@Convert(converter = ImportTypeConverter.class)
	@Column(name = "import_type", nullable = false, length = LEN_20)
	private ImportType importType;

	/**
	 * The log.
	 */
	@Column(name = "log")
	private String log;

	/**
	 * Gets the id.
	 *
	 * @return Returns the id.
	 */
	public String getId() {
		return id;
	}

	/**
	 * Sets the id.
	 *
	 * @param id The id to set.
	 */
	public void setId(final String id) {
		this.id = id;
	}

	/**
	 * Gets the election event id.
	 *
	 * @return Returns the electionEventId.
	 */
	public String getElectionEventIds() {
		return electionEventIds;
	}

	/**
	 * Sets the election event ids.
	 *
	 * @param electionEventIds the new election event ids
	 */
	public void setElectionEventIds(final String electionEventIds) {
		this.electionEventIds = electionEventIds;
	}

	/**
	 * Gets the content.
	 *
	 * @return Returns the content.
	 */
	public String getContent() {
		return content;
	}

	/**
	 * Sets the content.
	 *
	 * @param content The content to set.
	 */
	public void setContent(final String content) {
		this.content = content;
	}

	/**
	 * Gets the name.
	 *
	 * @return Returns the name.
	 */
	public String getName() {
		return name;
	}

	/**
	 * Sets the name.
	 *
	 * @param name The name to set.
	 */
	public void setName(final String name) {
		this.name = name;
	}

	/**
	 * Gets the status.
	 *
	 * @return Returns the status.
	 */
	public ImportStatus getStatus() {
		return status;
	}

	/**
	 * Sets the status.
	 *
	 * @param status The status to set.
	 */
	public void setStatus(final ImportStatus status) {
		this.status = status;
	}

	/**
	 * Gets the import type.
	 *
	 * @return Returns the importType.
	 */
	public ImportType getImportType() {
		return importType;
	}

	/**
	 * Sets the import type.
	 *
	 * @param importType The importType to set.
	 */
	public void setImportType(final ImportType importType) {
		this.importType = importType;
	}

	/**
	 * Gets the created.
	 *
	 * @return Returns the created.
	 */
	public Date getCreated() {
		return new Date(created.getTime());
	}

	/**
	 * Sets the created.
	 *
	 * @param created The created to set.
	 */
	public void setCreated(final Date created) {
		this.created = new Date(created.getTime());
	}

	/**
	 * Gets the last modified.
	 *
	 * @return Returns the lastModified.
	 */
	public Date getLastModified() {
		return new Date(lastModified.getTime());
	}

	/**
	 * Sets the last modified.
	 *
	 * @param lastModified The lastModified to set.
	 */
	public void setLastModified(final Date lastModified) {
		this.lastModified = new Date(lastModified.getTime());
	}

	/**
	 * Gets the log.
	 *
	 * @return Returns the log.
	 */
	public String getLog() {
		return log;
	}

	/**
	 * Sets the log.
	 *
	 * @param log The log to set.
	 */
	public void setLog(final String log) {
		this.log = log;
	}
}
