/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.configuration.core.export.rest.resource.translation;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Map;
import java.util.TreeMap;

/**
 * The Class AttributeFieldTranslationExportResource.
 */
public class AttributeFieldTranslationExportResource extends ArrayList<Map<String, String>> implements FieldTranslationExportResource {

	private static final long serialVersionUID = 3834478964407817494L;

	private AttributeFieldTranslationExportResource(final ArrayList<Map<String, String>> source) {
		super(source);
	}

	public static class AttributeFieldTranslationExportResourceBuilder {

		private final Map<Integer, Map<String, String>> dataEntries = new TreeMap<>();

		public void append(final Integer dataOrder, final String key, final String value) {
			dataEntries.put(dataOrder, Collections.singletonMap(key, value));
		}

		public AttributeFieldTranslationExportResource createAttributeFieldTranslationExportResource() {
			return new AttributeFieldTranslationExportResource(new ArrayList<>(dataEntries.values()));
		}

	}

}
