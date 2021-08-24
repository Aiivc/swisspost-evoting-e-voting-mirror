/*
 * (c) Copyright 2021 Swiss Post Ltd.
 */
package ch.post.it.evoting.backoffice.election.information.dataImport.service.bean;

import java.util.ArrayList;
import java.util.List;

import ch.post.it.evoting.backoffice.election.information.commons.bean.ListPage;
import ch.post.it.evoting.backoffice.election.information.commons.bean.ResponseError;
import ch.post.it.evoting.backoffice.election.information.model.entity.Import;

/**
 * The Class ImportRecordPage.
 */
public class ImportRecordPage extends ListPage {

	/**
	 * The imports.
	 */
	private final List<Import> imports;
	/**
	 * The errors.
	 */
	private final List<ResponseError> errors = new ArrayList<ResponseError>();

	/**
	 * Instantiates a new import record page.
	 *
	 * @param totalPages           the total pages
	 * @param totalElements        the total elements
	 * @param pageSize             the page size
	 * @param pageNumber           the page number
	 * @param numberOfPageElements the number of page elements
	 * @param imports              the imports
	 */
	public ImportRecordPage(final int totalPages, final long totalElements, final int pageSize, final int pageNumber, final int numberOfPageElements,
			final List<Import> imports) {
		super(pageSize, totalPages, totalElements, pageNumber, numberOfPageElements);
		this.imports = imports;
	}

	/**
	 * Gets the imports.
	 *
	 * @return Returns the imports.
	 */
	public List<Import> getImports() {
		return imports;
	}

	/**
	 * Gets the errors.
	 *
	 * @return Returns the errors.
	 */
	public List<ResponseError> getErrors() {
		return errors;
	}
}
