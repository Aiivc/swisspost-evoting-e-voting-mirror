/*
 * (c) Copyright 2021 Swiss Post Ltd.
 */
package ch.post.it.evoting.configuration.core.commons.pagination;

import java.util.HashMap;
import java.util.Map;
import java.util.Map.Entry;

import ch.post.it.evoting.backoffice.election.information.commons.util.SupportedSortingField;

/**
 * The Class OrderFieldMapper.
 */
public class OrderFieldMapper {

	/**
	 * The Constant TITLE.
	 */
	private static final String TITLE = "title";

	/**
	 * The Constant NAME.
	 */
	private static final String NAME = "name";

	/**
	 * The Constant ALIAS.
	 */
	private static final String ALIAS = "alias";

	/**
	 * The Constant STATUS.
	 */
	private static final String STATUS = "status";

	/**
	 * The Constant MODIFICATION_DATE.
	 */
	private static final String MODIFICATION_DATE = "modificationDate";

	/**
	 * The Constant TYPE.
	 */
	private static final String TYPE = "type";

	/**
	 * The Constant TEST.
	 */
	private static final String TEST = "test";

	/**
	 * The Constant mapper.
	 */
	private static final Map<String, String> mapper = new HashMap<String, String>();

	static {
		mapper.put(TITLE, SupportedSortingField.TITLE.getFieldName());
		mapper.put(NAME, SupportedSortingField.NAME.getFieldName());
		mapper.put(ALIAS, SupportedSortingField.ALIAS.getFieldName());
		mapper.put(STATUS, SupportedSortingField.STATUS.getFieldName());
		mapper.put(MODIFICATION_DATE, SupportedSortingField.LAST_MODIFIED.getFieldName());
		mapper.put(TYPE, SupportedSortingField.TYPE.getFieldName());
		mapper.put(TEST, SupportedSortingField.TEST.getFieldName());
	}

	/**
	 * Map from client to backend.
	 *
	 * @param clientField the client field
	 * @return the string
	 */
	public static String mapFromClientToBackend(final String clientField) {

		String backEndField = null;
		for (Entry<String, String> entry : mapper.entrySet()) {
			if (entry.getKey().equalsIgnoreCase(clientField)) {
				backEndField = entry.getValue();
				break;
			}
		}

		return backEndField;
	}

	/**
	 * Map from backend to client.
	 *
	 * @param backendField the backend field
	 * @return the string
	 */
	public static String mapFromBackendToClient(final String backendField) {
		String clientField = null;
		for (Entry<String, String> entry : mapper.entrySet()) {
			if (entry.getValue().equalsIgnoreCase(backendField)) {
				clientField = entry.getKey();
				break;
			}
		}
		return clientField;
	}

	/**
	 * Gets the default order field.
	 *
	 * @return the default order field
	 */
	public static String getDefaultOrderField() {
		return TITLE;
	}

}
