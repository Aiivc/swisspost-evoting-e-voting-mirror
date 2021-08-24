/*
 * (c) Copyright 2021 Swiss Post Ltd.
 */
package ch.post.it.evoting.backoffice.election.information.model.field.converter;

import javax.persistence.AttributeConverter;

import ch.post.it.evoting.backoffice.election.information.model.entity.ImportType;

/**
 * The Class ImportTypeConverter.
 */
public class ImportTypeConverter implements AttributeConverter<ImportType, String> {

	/**
	 * The Constant ELECTION_EVENT_JSON.
	 */
	private static final String ELECTION_EVENT_JSON = "ELECTION_EVENT_JSON";

	/**
	 * Converts the value stored in the entity attribute into the data representation to be stored in
	 * the database.
	 *
	 * @param attribute the entity attribute value to be converted
	 * @return the converted data to be stored in the database column
	 */
	@Override
	public String convertToDatabaseColumn(final ImportType attribute) {
		switch (attribute) {
		case ELECTION_EVENT_JSON:
			return ELECTION_EVENT_JSON;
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
	public ImportType convertToEntityAttribute(final String dbData) {
		switch (dbData) {
		case ELECTION_EVENT_JSON:
			return ImportType.ELECTION_EVENT_JSON;
		default:
			throw new IllegalArgumentException("Unknown" + dbData);
		}
	}
}
