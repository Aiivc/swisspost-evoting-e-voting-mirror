/*
 * (c) Copyright 2021 Swiss Post Ltd.
 */
package ch.post.it.evoting.backoffice.election.information.model.field.converter;

import javax.persistence.AttributeConverter;

import ch.post.it.evoting.backoffice.election.information.model.entity.ImportStatus;

/**
 * The Class ImportStatusConverter.
 */
public class ImportStatusConverter implements AttributeConverter<ImportStatus, Integer> {

	/**
	 * The Constant ONE.
	 */
	private static final int ZERO = 0;

	/**
	 * The Constant TWO.
	 */
	private static final int ONE = 1;

	/**
	 * Converts the value stored in the entity attribute into the data representation to be stored in
	 * the database.
	 *
	 * @param attribute the entity attribute value to be converted
	 * @return the converted data to be stored in the database column
	 */
	@Override
	public Integer convertToDatabaseColumn(final ImportStatus attribute) {
		switch (attribute) {
		case IMPORTED:
			return ONE;
		case FAILED:
			return ZERO;
		default:
			throw new IllegalArgumentException("Unknown" + attribute);
		}
	}

	/**
	 * Converts the data stored in the database column into the value to be stored in the entity
	 * attribute. Note that it is the responsibility of the converter writer to specify the correct
	 * dbData type for the corresponding column for use by the JDBC driver: i.e., persistence
	 * providers are not expected to do such type conversion.
	 *
	 * @param dbData the data from the database column to be converted
	 * @return the converted value to be stored in the entity attribute
	 */
	@Override
	public ImportStatus convertToEntityAttribute(final Integer dbData) {
		switch (dbData) {
		case ONE:
			return ImportStatus.IMPORTED;
		case ZERO:
			return ImportStatus.FAILED;
		default:
			throw new IllegalArgumentException("Unknown" + dbData);
		}
	}
}
