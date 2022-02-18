/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.backoffice.election.information.model.field.converter;

import javax.persistence.AttributeConverter;
import javax.persistence.Converter;

import ch.post.it.evoting.backoffice.election.information.model.entity.BallotBoxType;

@Converter
public class BallotBoxTypeConverter implements AttributeConverter<BallotBoxType, Integer> {

	/**
	 * The Constant ZERO.
	 */
	private static final int ZERO = 0;

	/**
	 * The Constant ONE.
	 */
	private static final int ONE = 1;

	/**
	 * Convert to database column.
	 *
	 * @param attribute the attribute
	 * @return the integer
	 * @see javax.persistence.AttributeConverter#convertToDatabaseColumn(java.lang.Object)
	 */
	@Override
	public Integer convertToDatabaseColumn(final BallotBoxType attribute) {
		switch (attribute) {
		case REGULAR:
			return ZERO;
		case TEST:
			return ONE;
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
	public BallotBoxType convertToEntityAttribute(final Integer dbData) {
		switch (dbData) {
		case ZERO:
			return BallotBoxType.REGULAR;
		case ONE:
			return BallotBoxType.TEST;
		default:
			throw new IllegalArgumentException("Unknown" + dbData);
		}
	}

}
