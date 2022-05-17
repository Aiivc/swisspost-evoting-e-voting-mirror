/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.configuration.core.contest.transformer;

import static org.apache.commons.lang3.StringUtils.isNotEmpty;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import ch.post.it.evoting.backoffice.election.information.model.entity.ExtraDataTypeValue;
import ch.post.it.evoting.backoffice.election.information.model.entity.PrimaryKeyGenerator;
import ch.post.it.evoting.backoffice.election.information.model.repository.ExtraDataTypeValueRepository;
import ch.post.it.evoting.configuration.core.contest.rest.resource.ExtraDataTypeValueRESTData;

@Component
public class ExtraDataTypesTransformer {

	private static final Comparator<ExtraDataTypeValueRESTData> COMPARATOR = (typeValue1, typeValue2) -> typeValue1.getOrder() - typeValue2
			.getOrder();

	@Autowired
	private ExtraDataTypeValueRepository extraDataTypeValueRepository;

	public Set<ExtraDataTypeValue> fromExtraDataTypesToExtraDataTypeValues(final Map<String, List<ExtraDataTypeValueRESTData>> extraDataTypes) {

		final Set<ExtraDataTypeValue> extraDataTypeValues = new HashSet<>();

		for (final Map.Entry<String, List<ExtraDataTypeValueRESTData>> extraDataTypeEntry : extraDataTypes.entrySet()) {

			final List<ExtraDataTypeValueRESTData> typeValues = extraDataTypeEntry.getValue();
			final String type = extraDataTypeEntry.getKey();

			int valuesOrder = 0;
			for (final ExtraDataTypeValueRESTData extraDataTypeValueRequestData : typeValues) {

				Optional<ExtraDataTypeValue> extraDataTypeValueOpt = Optional.empty();

				if (isNotEmpty(extraDataTypeValueRequestData.getId())) {
					extraDataTypeValueOpt = extraDataTypeValueRepository.findById(extraDataTypeValueRequestData.getId());
				}

				final ExtraDataTypeValue extraDataTypeValue = extraDataTypeValueOpt.orElseGet(() -> {
					ExtraDataTypeValue newExtraDTV = new ExtraDataTypeValue();
					newExtraDTV.setId(PrimaryKeyGenerator.generate());
					return newExtraDTV;
				});

				extraDataTypeValue.setType(type);
				extraDataTypeValue.setOrder(valuesOrder);
				extraDataTypeValue.setValue(extraDataTypeValueRequestData.getName());
				extraDataTypeValue.setKey(extraDataTypeValueRequestData.getKey());

				extraDataTypeValues.add(extraDataTypeValue);

				valuesOrder++;
			}
		}

		return extraDataTypeValues;
	}

	public Map<String, List<ExtraDataTypeValueRESTData>> fromExtraDataTypeValuesToExtraDataTypes(final Set<ExtraDataTypeValue> extraDataTypeValues) {

		final Map<String, List<ExtraDataTypeValueRESTData>> extraDataTypes = new HashMap<>();

		for (final ExtraDataTypeValue extraDataTypeValue : extraDataTypeValues) {

			final ExtraDataTypeValueRESTData extraDataTypeValueRESTData = new ExtraDataTypeValueRESTData();

			extraDataTypeValueRESTData.setId(extraDataTypeValue.getId());
			extraDataTypeValueRESTData.setOrder(extraDataTypeValue.getOrder());
			extraDataTypeValueRESTData.setName(extraDataTypeValue.getValue());
			extraDataTypeValueRESTData.setKey(extraDataTypeValue.getKey());

			if (!extraDataTypes.containsKey(extraDataTypeValue.getType())) {
				extraDataTypes.put(extraDataTypeValue.getType(), new ArrayList<>());
			}

			extraDataTypes.get(extraDataTypeValue.getType()).add(extraDataTypeValueRESTData);
		}

		for (final Map.Entry<String, List<ExtraDataTypeValueRESTData>> entry : extraDataTypes.entrySet()) {
			Collections.sort(entry.getValue(), COMPARATOR);
		}

		return extraDataTypes;
	}

}
