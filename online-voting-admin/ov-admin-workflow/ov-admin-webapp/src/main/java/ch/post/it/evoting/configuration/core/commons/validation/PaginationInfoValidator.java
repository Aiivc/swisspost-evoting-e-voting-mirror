/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.configuration.core.commons.validation;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;
import org.springframework.validation.Errors;

import ch.post.it.evoting.backoffice.election.information.commons.locale.LocaleService;
import ch.post.it.evoting.configuration.core.commons.pagination.OrderFieldMapper;
import ch.post.it.evoting.configuration.core.commons.pagination.PaginationInfo;
import ch.post.it.evoting.configuration.core.election.event.service.impl.OrderDirection;

/**
 * The Class GetElectionEventValidator.
 */
@Component
@Scope("prototype")
public class PaginationInfoValidator {

	/**
	 * The Constant DEFAULT_OFFSET.
	 */
	private static final int DEFAULT_OFFSET = 0;

	/**
	 * The Constant DEFAULT_LIMIT.
	 */
	private static final int DEFAULT_LIMIT = 5;

	/**
	 * The Constant SPLITTER.
	 */
	private static final String SPLITTER = ",";

	/**
	 * The sort field.
	 */
	private String sortField = OrderFieldMapper.getDefaultOrderField();

	/**
	 * The order direction.
	 */
	private String orderDirection = OrderDirection.getDefaultOrdering().getDirectionName();

	/**
	 * The locale service.
	 */
	@Autowired
	private LocaleService localeService;

	/**
	 * Instantiates a new pagination info validator.
	 */
	public PaginationInfoValidator() {
		super();
	}

	/**
	 * Instantiates a new gets the election event validator.
	 *
	 * @param localeService the locale service
	 */
	public PaginationInfoValidator(final LocaleService localeService) {
		this.localeService = localeService;
	}

	/**
	 * Validate.
	 *
	 * @param target the target
	 * @param errors the errors
	 * @see org.springframework.validation.Validator#validate(java.lang.Object, org.springframework.validation.Errors)
	 */
	public void validateOffsetLimitAndSortings(final Object target, final Errors errors) {
		final PaginationInfo paginationInfo = (PaginationInfo) target;

		paginationInfo.setFinalOffset(validateOffset(paginationInfo.getOffset()));
		paginationInfo.setFinalLimit(validateLimit(paginationInfo.getLimit()));

		paginationInfo.setOrderFieldNamesStrArray(validateAndExtractOrderFieldNames(paginationInfo.getOrderFieldNames()));

		final String[] orderDirectionsStrArray = validateAndExtractOrderDirections(paginationInfo.getOrderDirections());
		paginationInfo
				.setOrderDirectionsStrArray(validateAndAlignDirections(paginationInfo.getOrderFieldNamesStrArray().length, orderDirectionsStrArray));

	}

	/**
	 * Validate offset and limit.
	 *
	 * @param target the target
	 * @param errors the errors
	 */
	public void validateOffsetAndLimit(final Object target, final Errors errors) {
		final PaginationInfo paginationInfo = (PaginationInfo) target;

		paginationInfo.setFinalOffset(validateOffset(paginationInfo.getOffset()));
		paginationInfo.setFinalLimit(validateLimit(paginationInfo.getLimit()));
	}

	/**
	 * Validate offset.
	 *
	 * @param offset the offset
	 * @return the int
	 */
	private int validateOffset(final String offset) {

		int result = DEFAULT_OFFSET;

		if (offset == null) {
			return result;
		}

		try {
			if (!StringUtils.isNumeric(offset)) {
				return result;
			}

			result = Integer.parseInt(offset);

		} catch (final NumberFormatException nfe) {
			return result;
		}

		return result;

	}

	/**
	 * Validate limit.
	 *
	 * @param limit the limit
	 * @return the string
	 */
	private int validateLimit(final String limit) {

		int result = DEFAULT_LIMIT;

		if (limit == null) {
			return result;
		}

		try {
			if (!StringUtils.isNumeric(limit)) {
				return result;
			}

			result = Integer.parseInt(limit);

		} catch (final NumberFormatException nfe) {
			return result;
		}

		return result;
	}

	/**
	 * Validate order field names.
	 *
	 * @param orderFieldNames the order field names
	 * @return the string
	 */
	private String[] validateAndExtractOrderFieldNames(final String orderFieldNames) {

		String orderSortFieldNames = orderFieldNames;

		if (orderSortFieldNames == null) {
			orderSortFieldNames = sortField;
		}

		final String[] orderFieldNamesStrArray = orderSortFieldNames.split(SPLITTER);

		final List<String> finalFields = new ArrayList<String>();

		for (final String field : orderFieldNamesStrArray) {

			if (OrderFieldMapper.mapFromClientToBackend(field) != null) {
				finalFields.add(OrderFieldMapper.mapFromClientToBackend(field));
			}
		}

		if (finalFields.isEmpty()) {
			finalFields.add(sortField);
		}

		return finalFields.toArray(new String[finalFields.size()]);
	}

	/**
	 * Validate order directions.
	 *
	 * @param orderDirections the order directions
	 * @return the string
	 */
	private String[] validateAndExtractOrderDirections(final String orderDirections) {

		String fixedOrdering = orderDirections;

		if (fixedOrdering == null) {
			fixedOrdering = orderDirection;
		}

		final String[] orderDirectionsStrArray = fixedOrdering.split(SPLITTER);

		for (int i = 0; i < orderDirectionsStrArray.length; i++) {
			if (OrderDirection.fromString(orderDirectionsStrArray[i]) == null) {
				orderDirectionsStrArray[i] = orderDirection;
			}
		}

		return orderDirectionsStrArray;

	}

	/**
	 * Validate and align directions.
	 *
	 * @param fieldNamesLength        the field names length
	 * @param orderDirectionsStrArray the order directions str array
	 * @return the string[]
	 */
	private String[] validateAndAlignDirections(final int fieldNamesLength, final String[] orderDirectionsStrArray) {

		final int initialDirectionLength = orderDirectionsStrArray.length;

		if (fieldNamesLength == initialDirectionLength) {
			return orderDirectionsStrArray;
		}

		String[] equalFieldsOrderDirectionsStrArray = orderDirectionsStrArray;

		if (Integer.compare(fieldNamesLength, initialDirectionLength) > 0) {
			equalFieldsOrderDirectionsStrArray = increaseOrderArrayToEqualTheFields(equalFieldsOrderDirectionsStrArray, fieldNamesLength);

		} else if (Integer.compare(fieldNamesLength, initialDirectionLength) < 0) {
			equalFieldsOrderDirectionsStrArray = decreaseOrderArrayToEqualTheFields(equalFieldsOrderDirectionsStrArray, fieldNamesLength);
		}

		return equalFieldsOrderDirectionsStrArray;
	}

	/**
	 * Increase order array to equal the fields.
	 *
	 * @param orderDirectionsStrArray the order directions str array
	 * @param fieldNamesLength        the field names length
	 * @return the string[]
	 */
	private String[] increaseOrderArrayToEqualTheFields(final String[] orderDirectionsStrArray, final int fieldNamesLength) {

		final String[] newOrderDirectionsStrArray = new String[fieldNamesLength];

		Arrays.copyOf(orderDirectionsStrArray, fieldNamesLength);

		for (int i = 0; i < newOrderDirectionsStrArray.length; i++) {
			if (newOrderDirectionsStrArray[i] == null) {
				newOrderDirectionsStrArray[i] = OrderDirection.ASC.name().toLowerCase(localeService.getCurrentUserLocale());
			}
		}

		return newOrderDirectionsStrArray;
	}

	/**
	 * Decrease order array to equal the fields.
	 *
	 * @param orderDirectionsStrArray the order directions str array
	 * @param fieldNamesLength        the field names length
	 * @return the string[]
	 */
	private String[] decreaseOrderArrayToEqualTheFields(final String[] orderDirectionsStrArray, final int fieldNamesLength) {

		return Arrays.copyOf(orderDirectionsStrArray, fieldNamesLength);
	}

	/**
	 * Sets the sort field.
	 *
	 * @param sortField The sortField to set.
	 */
	public void setSortField(final String sortField) {
		this.sortField = sortField;
	}

	/**
	 * Sets the order direction.
	 *
	 * @param orderDirection The orderDirection to set.
	 */
	public void setOrderDirection(final String orderDirection) {
		this.orderDirection = orderDirection;
	}

}
