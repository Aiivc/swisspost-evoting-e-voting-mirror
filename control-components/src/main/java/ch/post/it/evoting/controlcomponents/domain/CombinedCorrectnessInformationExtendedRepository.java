/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.controlcomponents.domain;

import org.springframework.data.repository.CrudRepository;

import ch.post.it.evoting.controlcomponents.domain.primarykey.CombinedCorrectnessInformationExtendedPrimaryKey;

public interface CombinedCorrectnessInformationExtendedRepository
		extends CrudRepository<CombinedCorrectnessInformationExtended, CombinedCorrectnessInformationExtendedPrimaryKey> {
}
