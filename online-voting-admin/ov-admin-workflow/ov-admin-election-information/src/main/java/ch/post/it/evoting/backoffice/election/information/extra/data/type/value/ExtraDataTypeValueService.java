/*
 * (c) Copyright 2021 Swiss Post Ltd.
 */
package ch.post.it.evoting.backoffice.election.information.extra.data.type.value;

import java.util.Set;

import ch.post.it.evoting.backoffice.election.information.model.entity.Contest;
import ch.post.it.evoting.backoffice.election.information.model.entity.ExtraDataTypeValue;

/**
 * The Interface ExtraDataTypeValueService.
 */
public interface ExtraDataTypeValueService {

	void deleteNotListedExtraDataTypes(Contest contest, Set<ExtraDataTypeValue> extraDataTypeValues);

}
