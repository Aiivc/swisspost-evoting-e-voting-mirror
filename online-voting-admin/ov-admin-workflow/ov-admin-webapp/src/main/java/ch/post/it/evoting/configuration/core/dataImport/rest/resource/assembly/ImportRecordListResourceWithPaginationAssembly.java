/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.configuration.core.dataImport.rest.resource.assembly;

import java.util.Arrays;
import java.util.List;
import java.util.Locale;

import ch.post.it.evoting.backoffice.election.information.dataImport.service.bean.ImportRecordPage;
import ch.post.it.evoting.backoffice.election.information.model.entity.Import;
import ch.post.it.evoting.configuration.core.commons.locale.DateTimeHelper;
import ch.post.it.evoting.configuration.core.commons.logging.LogUtil;
import ch.post.it.evoting.configuration.core.commons.pagination.OrderFieldMapper;
import ch.post.it.evoting.configuration.core.commons.pagination.PaginationInfo;
import ch.post.it.evoting.configuration.core.dataImport.rest.resource.ImportRecordListResourceWithPagination;
import ch.post.it.evoting.configuration.core.dataImport.rest.resource.ImportRecordResource;
import ch.post.it.evoting.configuration.core.election.event.service.impl.OrderDirection;

/**
 * The Class ImportRecordListResourceWithPaginationAssembly.
 */
public class ImportRecordListResourceWithPaginationAssembly {

	/**
	 * The Constant IMPORT.
	 */
	private static final String IMPORT = "Import";

	/**
	 * The Constant SEPARATOR.
	 */
	private static final String SEPARATOR = ",";

	/**
	 * The import record page.
	 */
	private final ImportRecordPage importRecordPage;

	/**
	 * The pagination info.
	 */
	private final PaginationInfo paginationInfo;

	/**
	 * The locale.
	 */
	private final Locale locale;

	/**
	 * Instantiates a new import record list resource with pagination assembly.
	 *
	 * @param importRecordPage the import record page
	 * @param paginationInfo   the pagination info
	 * @param locale           the locale
	 */
	public ImportRecordListResourceWithPaginationAssembly(final ImportRecordPage importRecordPage, final PaginationInfo paginationInfo,
			final Locale locale) {

		this.importRecordPage = importRecordPage;
		this.paginationInfo = paginationInfo;
		this.locale = locale;
	}

	/**
	 * To resource.
	 *
	 * @return the import record list resource with pagination
	 */
	public ImportRecordListResourceWithPagination toResource() {
		final ImportRecordListResourceWithPagination importRecordListResourceWithPagination = buildList();
		buildPagination(importRecordListResourceWithPagination);
		return importRecordListResourceWithPagination;
	}

	/**
	 * Builds the list.
	 *
	 * @return the import record list resource with pagination
	 */
	private ImportRecordListResourceWithPagination buildList() {

		final List<Import> importRecords = importRecordPage.getImports();

		final ImportRecordListResourceWithPagination importRecordListResourceWithPagination = new ImportRecordListResourceWithPagination();

		importRecordListResourceWithPagination.setResourceType(IMPORT);

		for (final Import importRecord : importRecords) {
			buildFields(importRecordListResourceWithPagination, importRecord);
		}

		importRecordListResourceWithPagination.setErrors(importRecordPage.getErrors());

		return importRecordListResourceWithPagination;
	}

	/**
	 * Builds the fields.
	 *
	 * @param importRecordListResourceWithPagination the import record list resource with pagination
	 * @param importRecord                           the import record
	 */
	private void buildFields(final ImportRecordListResourceWithPagination importRecordListResourceWithPagination, final Import importRecord) {

		final ImportRecordResource importRecordResource = new ImportRecordResource();

		buildBasicFields(importRecordResource, importRecord);

		importRecordListResourceWithPagination.getEntities().add(importRecordResource);
	}

	/**
	 * Builds the basic fields.
	 *
	 * @param importRecordResource the import record resource
	 * @param importRecord         the import record
	 */
	private void buildBasicFields(final ImportRecordResource importRecordResource, final Import importRecord) {

		importRecordResource.setResourceId(importRecord.getId());
		importRecordResource.setName(importRecord.getName());
		importRecordResource.setLog(importRecord.getLog().replace("\n", "\r\n"));

		importRecordResource.setStatus(importRecord.getStatus().getStatusKeyWord());
		importRecordResource.setModificationDate(DateTimeHelper.getDateFormattedToUTCWithISO(importRecord.getLastModified()));
	}

	/**
	 * Builds the pagination.
	 *
	 * @param importRecordListResourceWithPagination the import record list resource with pagination
	 */
	private void buildPagination(final ImportRecordListResourceWithPagination importRecordListResourceWithPagination) {

		importRecordListResourceWithPagination.getPagination().setLimit(paginationInfo.getFinalLimit());

		importRecordListResourceWithPagination.getPagination().setOffset(paginationInfo.getFinalOffset());

		importRecordListResourceWithPagination.getPagination().setCount(importRecordPage.getTotalElements());

		final StringBuilder fields = new StringBuilder();
		final StringBuilder ordering = new StringBuilder();

		buildFieldAndOrder(fields, ordering);

		importRecordListResourceWithPagination.getSort().setOrderFieldName(fields.toString());
		importRecordListResourceWithPagination.getSort().setOrderDirection(ordering.toString());
	}

	/**
	 * Builds the field and order.
	 *
	 * @param fields   the fields
	 * @param ordering the ordering
	 */
	private void buildFieldAndOrder(final StringBuilder fields, final StringBuilder ordering) {

		boolean fieldError = false;
		boolean orderError = false;

		final String[] orderFieldNamesStrArray = paginationInfo.getOrderFieldNamesStrArray();
		final String[] orderFieldNames = Arrays.copyOf(orderFieldNamesStrArray, orderFieldNamesStrArray.length);

		final String[] orderDirectionsStrArray = paginationInfo.getOrderDirectionsStrArray();
		final String[] orderDirections = Arrays.copyOf(orderDirectionsStrArray, orderDirectionsStrArray.length);

		for (int i = 0; i < orderFieldNames.length; i++) {

			if (buildField(orderFieldNames[i]) == null) {
				fieldError = true;
			} else {
				fields.append(buildField(orderFieldNames[i]));
			}

			if (buildOrder(orderDirections[i]) == null) {
				orderError = true;
			} else {
				ordering.append(buildOrder(orderDirections[i]));
			}

			if (i + 1 != orderFieldNames.length) {
				if (!fieldError) {
					fields.append(SEPARATOR);
				}

				if (!orderError) {
					ordering.append(SEPARATOR);
				}
			}
		}
	}

	/**
	 * Builds the field.
	 *
	 * @param enumField the enum field
	 * @return the string
	 */
	private String buildField(final String enumField) {

		String field = null;
		try {
			if (OrderFieldMapper.mapFromBackendToClient(enumField) != null) {
				field = OrderFieldMapper.mapFromBackendToClient(enumField);
			}
			// Locale
		} catch (final IllegalArgumentException iae) {
			LogUtil.warn(iae, "Error trying to build the field.");
			return null;
		}
		return field;
	}

	/**
	 * Builds the order.
	 *
	 * @param enumOrder the enum order
	 * @return the string
	 */
	private String buildOrder(final String enumOrder) {
		String order = null;
		try {
			order = OrderDirection.valueOf(enumOrder.toUpperCase(locale)).getDirectionName().toUpperCase(locale);
		} catch (final IllegalArgumentException iae) {
			LogUtil.warn(iae, "Error trying to build the order.");
			return null;
		}
		return order;
	}

}
