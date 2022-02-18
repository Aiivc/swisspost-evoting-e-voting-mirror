/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.backoffice.election.information.model.field.converter;

import javax.persistence.AttributeConverter;
import javax.persistence.Converter;

import ch.post.it.evoting.backoffice.election.information.model.entity.Status;

/**
 * The Class ElectionEventStatusConverter.
 */
@Converter
public class StatusConverter implements AttributeConverter<Status, Integer> {

	private static final int ONE = 1;

	private static final int TWO = 2;

	private static final int THREE = 3;

	private static final int FOUR = 4;

	/**
	 * Convert to database column.
	 *
	 * @param attribute the attribute
	 * @return the integer
	 * @see javax.persistence.AttributeConverter#convertToDatabaseColumn(java.lang.Object)
	 */
	@Override
	public Integer convertToDatabaseColumn(final Status attribute) {
		switch (attribute) {
		case NEW:
			return ONE;
		case LOCKED:
			return TWO;
		case CLOSED:
			return THREE;
		case MIXED:
			return FOUR;
		default:
			throw new IllegalArgumentException("Unknown" + attribute);
		}
	}

	/**
	 * Convert to entity attribute.
	 *
	 * @param dbData the db data
	 * @return the status
	 * @see javax.persistence.AttributeConverter#convertToEntityAttribute(java.lang.Object)
	 */
	@Override
	public Status convertToEntityAttribute(final Integer dbData) {
		switch (dbData) {
		case ONE:
			return Status.NEW;
		case TWO:
			return Status.LOCKED;
		case THREE:
			return Status.CLOSED;
		case FOUR:
			return Status.MIXED;
		default:
			throw new IllegalArgumentException("Unknown" + dbData);
		}
	}

}
