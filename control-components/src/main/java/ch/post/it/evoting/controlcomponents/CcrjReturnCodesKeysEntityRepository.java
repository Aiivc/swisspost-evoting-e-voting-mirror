/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.controlcomponents;

import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface CcrjReturnCodesKeysEntityRepository extends CrudRepository<CcrjReturnCodesKeysEntity, String> {
}
