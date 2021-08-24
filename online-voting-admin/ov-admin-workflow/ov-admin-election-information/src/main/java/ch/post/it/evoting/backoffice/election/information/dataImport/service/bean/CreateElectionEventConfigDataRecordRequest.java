/*
 * (c) Copyright 2021 Swiss Post Ltd.
 */
package ch.post.it.evoting.backoffice.election.information.dataImport.service.bean;

import java.util.List;

import ch.post.it.evoting.backoffice.election.information.model.entity.ImportStatus;

/**
 * The Class CreateElectionEventConfigDataRecordRequest.
 */
public class CreateElectionEventConfigDataRecordRequest {

	/**
	 * The election event ids.
	 */
	private List<String> electionEventIds;

	/**
	 * The filename.
	 */
	private String filename;

	/**
	 * The content.
	 */
	private String content;

	/**
	 * The log.
	 */
	private String log;

	/**
	 * The import status.
	 */
	private ImportStatus importStatus;

	/**
	 * Gets the filename.
	 *
	 * @return Returns the filename.
	 */
	public String getFilename() {
		return filename;
	}

	/**
	 * Sets the filename.
	 *
	 * @param filename The filename to set.
	 */
	public void setFilename(final String filename) {
		this.filename = filename;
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

	/**
	 * Gets the import status.
	 *
	 * @return Returns the importStatus.
	 */
	public ImportStatus getImportStatus() {
		return importStatus;
	}

	/**
	 * Sets the import status.
	 *
	 * @param importStatus The importStatus to set.
	 */
	public void setImportStatus(final ImportStatus importStatus) {
		this.importStatus = importStatus;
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
	 * Gets the election event ids.
	 *
	 * @return Returns the electionEventIds.
	 */
	public List<String> getElectionEventIds() {
		return electionEventIds;
	}

	/**
	 * Sets the election event ids.
	 *
	 * @param electionEventIds The electionEventIds to set.
	 */
	public void setElectionEventIds(final List<String> electionEventIds) {
		this.electionEventIds = electionEventIds;
	}
}
